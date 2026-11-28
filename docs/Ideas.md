# DisposableByteBuffer
On Resource.loadBuffer(path) we return a ByteBuffer that then after we need to clear with MemoryUtil.memFree(file);
We could instead create a wrapper implementing disposable, so the return type tells that this elements has to be disposed, and the dispose behavior is set.

# Debug renderer to render StaticChunks on a scene