# DrawBatch, BatchSet
They now trust the MeshInstance won't change its material, which won't be true in the future, an instance should be allowed to change materials.
So they need to be notified so they recalculate.

# OpenGlTest depends on makeContextCurrent
Which cant be deleted since that implies having that line on the gl side, which forces us to sue glfw, we need a propper abstraction.