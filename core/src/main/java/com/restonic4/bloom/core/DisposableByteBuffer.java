package com.restonic4.bloom.core;

import org.lwjgl.system.MemoryUtil;

import java.nio.*;

public record DisposableByteBuffer(ByteBuffer buffer) implements Disposable {
    @Override
    public void dispose() {
        MemoryUtil.memFree(this.buffer);
    }
}
