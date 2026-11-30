package com.restonic4.bloom.backends.vulkan.pipeline;

import com.restonic4.bloom.backends.vulkan.device.VulkanLogicalDevice;
import com.restonic4.bloom.backends.vulkan.shader.VulkanShaderStage;
import com.restonic4.bloom.core.memory.Disposable;
import com.restonic4.bloom.core.scene.MeshData;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import java.nio.LongBuffer;
import java.util.Objects;

import static org.lwjgl.vulkan.VK10.*;

public final class VulkanGraphicsPipeline implements Disposable {
    /** Vertex buffer slots: the mesh's vertices (stepped per vertex) and the model matrices (stepped per instance). */
    public static final int MESH_BINDING = 0;
    public static final int INSTANCE_BINDING = 1;

    /**
     * Vertex input locations. They must match the {@code layout(location = N)} inputs in {@code triangle.vert}
     * TODO: by hand for now; the shaders can use these once our own compiler can inject them.
     * The model matrix is 4 consecutive locations, one per column, starting at {@link #INSTANCE_MODEL_LOCATION}.
     */
    public static final int POSITION_LOCATION = 0;
    public static final int UV_LOCATION = 1;
    public static final int INSTANCE_MODEL_LOCATION = 2;

    private final VkDevice device;
    private final VulkanPipelineLayout layout;
    private final long handle;

    private VulkanGraphicsPipeline(VkDevice device, VulkanPipelineLayout layout, long handle) {
        this.device = device;
        this.layout = layout;
        this.handle = handle;
    }

    public static VulkanGraphicsPipeline create(
            VulkanLogicalDevice logicalDevice,
            VulkanPipelineLayout layout,
            int colorFormat,
            int depthFormat,
            VulkanShaderStage... shaderStages
    ) {
        Objects.requireNonNull(logicalDevice, "logicalDevice");
        Objects.requireNonNull(layout, "layout");
        Objects.requireNonNull(shaderStages, "shaderStages");

        if (colorFormat == VK_FORMAT_UNDEFINED) {
            throw new IllegalArgumentException("Color format must be defined");
        }

        if (depthFormat == VK_FORMAT_UNDEFINED) {
            throw new IllegalArgumentException("Depth format must be defined");
        }

        validateShaderStages(shaderStages);

        VkDevice device = logicalDevice.getHandle();

        try (MemoryStack stack = MemoryStack.stackPush()) {

            // Shader stages

            VkPipelineShaderStageCreateInfo.Buffer stages = VkPipelineShaderStageCreateInfo.calloc(shaderStages.length, stack);
            for (int i = 0; i < shaderStages.length; i++) {
                stages.get(i).set(shaderStages[i].createInfo(stack));
            }

            // MESH_BINDING = interleaved P+N+T+UV per vertex (only position and UV are read so far)
            // INSTANCE_BINDING = one model mat4 per instance

            VkVertexInputBindingDescription.Buffer bindings = VkVertexInputBindingDescription.calloc(2, stack);
            bindings.get(0)
                    .binding(MESH_BINDING)
                    .stride(MeshData.FLOATS_PER_VERTEX * Float.BYTES)
                    .inputRate(VK_VERTEX_INPUT_RATE_VERTEX);
            bindings.get(1)
                    .binding(INSTANCE_BINDING)
                    .stride(16 * Float.BYTES)
                    .inputRate(VK_VERTEX_INPUT_RATE_INSTANCE);

            VkVertexInputAttributeDescription.Buffer attributes = VkVertexInputAttributeDescription.calloc(6, stack);
            attributes.get(0)
                    .binding(MESH_BINDING)
                    .location(POSITION_LOCATION)
                    .format(VK_FORMAT_R32G32B32_SFLOAT)
                    .offset(0);
            attributes.get(1)
                    .binding(MESH_BINDING)
                    .location(UV_LOCATION)
                    .format(VK_FORMAT_R32G32_SFLOAT)
                    .offset(MeshData.UV_OFFSET_FLOATS * Float.BYTES);

            // A mat4 occupies 4 consecutive locations, one vec4 column each
            for (int column = 0; column < 4; column++) {
                attributes.get(2 + column)
                        .binding(INSTANCE_BINDING)
                        .location(INSTANCE_MODEL_LOCATION + column)
                        .format(VK_FORMAT_R32G32B32A32_SFLOAT)
                        .offset(column * 4 * Float.BYTES);
            }

            VkPipelineVertexInputStateCreateInfo vertexInput = VkPipelineVertexInputStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .pVertexBindingDescriptions(bindings)
                    .pVertexAttributeDescriptions(attributes);

            // Input assembly

            VkPipelineInputAssemblyStateCreateInfo inputAssembly = VkPipelineInputAssemblyStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .topology(VK_PRIMITIVE_TOPOLOGY_TRIANGLE_LIST)
                    .primitiveRestartEnable(false);

            // Viewport and scissor

            VkPipelineViewportStateCreateInfo viewportState = VkPipelineViewportStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .viewportCount(1)
                    .scissorCount(1);

            // Rasterization

            VkPipelineRasterizationStateCreateInfo rasterization = VkPipelineRasterizationStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .depthClampEnable(false)
                    .rasterizerDiscardEnable(false)
                    .polygonMode(VK_POLYGON_MODE_FILL)
                    .cullMode(VK_CULL_MODE_BACK_BIT)
                    .frontFace(VK_FRONT_FACE_COUNTER_CLOCKWISE)
                    .depthBiasEnable(false)
                    .lineWidth(1.0f);

            // Multisampling

            VkPipelineMultisampleStateCreateInfo multisampling = VkPipelineMultisampleStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .rasterizationSamples(VK_SAMPLE_COUNT_1_BIT)
                    .sampleShadingEnable(false);

            // Depth: keep the fragment closest to the camera (smaller depth wins)

            VkPipelineDepthStencilStateCreateInfo depthStencil = VkPipelineDepthStencilStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .depthTestEnable(true)
                    .depthWriteEnable(true)
                    .depthCompareOp(VK_COMPARE_OP_LESS)
                    .depthBoundsTestEnable(false)
                    .stencilTestEnable(false);

            // Color blending: write RGBA, no blending

            VkPipelineColorBlendAttachmentState.Buffer colorAttachment = VkPipelineColorBlendAttachmentState.calloc(1, stack);

            colorAttachment.get(0)
                    .blendEnable(false)
                    .colorWriteMask(
                        VK_COLOR_COMPONENT_R_BIT
                            | VK_COLOR_COMPONENT_G_BIT
                            | VK_COLOR_COMPONENT_B_BIT
                            | VK_COLOR_COMPONENT_A_BIT
                    );

            VkPipelineColorBlendStateCreateInfo colorBlending = VkPipelineColorBlendStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .logicOpEnable(false)
                    .logicOp(VK_LOGIC_OP_COPY)
                    .attachmentCount(1)
                    .pAttachments(colorAttachment);

            // Dynamic state

            VkPipelineDynamicStateCreateInfo dynamicState = VkPipelineDynamicStateCreateInfo.calloc(stack)
                    .sType$Default()
                    .pDynamicStates(stack.ints(VK_DYNAMIC_STATE_VIEWPORT, VK_DYNAMIC_STATE_SCISSOR));

            // Dynamic rendering

            VkPipelineRenderingCreateInfo renderingInfo = VkPipelineRenderingCreateInfo.calloc(stack)
                    .sType$Default()
                    .colorAttachmentCount(1)
                    .pColorAttachmentFormats(stack.ints(colorFormat))
                    .depthAttachmentFormat(depthFormat)
                    .stencilAttachmentFormat(VK_FORMAT_UNDEFINED);

            // Graphics pipeline

            VkGraphicsPipelineCreateInfo.Buffer pipelineInfo = VkGraphicsPipelineCreateInfo.calloc(1, stack);

            pipelineInfo.get(0)
                    .sType$Default()
                    .pNext(renderingInfo.address())
                    .stageCount(shaderStages.length)
                    .pStages(stages)
                    .pVertexInputState(vertexInput)
                    .pInputAssemblyState(inputAssembly)
                    .pViewportState(viewportState)
                    .pRasterizationState(rasterization)
                    .pMultisampleState(multisampling)
                    .pDepthStencilState(depthStencil)
                    .pColorBlendState(colorBlending)
                    .pDynamicState(dynamicState)
                    .layout(layout.getHandle())
                    .renderPass(VK_NULL_HANDLE)
                    .subpass(0)
                    .basePipelineHandle(VK_NULL_HANDLE)
                    .basePipelineIndex(-1);

            LongBuffer pPipeline = stack.mallocLong(1);

            int result = vkCreateGraphicsPipelines(device, VK_NULL_HANDLE, pipelineInfo, null, pPipeline);
            if (result != VK_SUCCESS) {
                throw new IllegalStateException("Failed to create graphics pipeline: " + result);
            }

            return new VulkanGraphicsPipeline(device, layout, pPipeline.get(0));
        }
    }

    private static void validateShaderStages(VulkanShaderStage[] stages) {
        if (stages.length == 0) throw new IllegalArgumentException("At least vertex and fragment shaders are required");

        boolean vertex = false;
        boolean fragment = false;
        boolean geometry = false;

        for (VulkanShaderStage shaderStage : stages) {
            Objects.requireNonNull(shaderStage, "shaderStage");

            int stage = shaderStage.stage();

            if (stage == VK_SHADER_STAGE_VERTEX_BIT) {
                if (vertex) throw new IllegalArgumentException("Duplicate vertex shader stage");
                vertex = true;
            } else if (stage == VK_SHADER_STAGE_FRAGMENT_BIT) {
                if (fragment) throw new IllegalArgumentException("Duplicate fragment shader stage");
                fragment = true;
            } else if (stage == VK_SHADER_STAGE_GEOMETRY_BIT) {
                if (geometry) throw new IllegalArgumentException("Duplicate geometry shader stage");
                geometry = true;
            } else {
                throw new IllegalArgumentException("Unsupported graphics shader stage: " + stage + ". Supported: vertex, geometry, fragment.");
            }
        }

        if (!vertex || !fragment) {
            throw new IllegalArgumentException("A graphics pipeline requires vertex and fragment stages, we are missing one or both.");
        }
    }

    public long getHandle() { return handle; }
    public VulkanPipelineLayout getLayout() { return layout; }

    @Override
    public void dispose() {
        vkDestroyPipeline(device, handle, null);
    }
}