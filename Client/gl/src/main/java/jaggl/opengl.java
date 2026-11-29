package jaggl;

import com.jogamp.opengl.GL2;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import javax.media.opengl.GL;

public final class opengl implements GL {
    private final GL2 delegate;

    opengl(GL2 delegate) {
        this.delegate = delegate;
    }

    public void glBindTexture(int target, int texture) {
        delegate.glBindTexture(target, texture);
    }

    public void glShaderSourceARB(int shaderObj, int count, String[] string, int[] length, int lengthOffset) {
        delegate.glShaderSource(shaderObj, count, string, length, lengthOffset);
    }

    public void glFogf(int pname, float param) {
        delegate.glFogf(pname, param);
    }

    public void glUseProgramObjectARB(int programObj) {
        delegate.glUseProgram(programObj);
    }

    public void glGetIntegerv(int pname, int[] data, int dataOffset) {
        delegate.glGetIntegerv(pname, data, dataOffset);
    }

    public void glGenFramebuffersEXT(int n, int[] framebuffers, int framebuffersOffset) {
        delegate.glGenFramebuffers(n, framebuffers, framebuffersOffset);
    }

    public void glTexGenfv(int coord, int pname, float[] params, int paramsOffset) {
        delegate.glTexGenfv(coord, pname, params, paramsOffset);
    }

    public void glPushAttrib(int mask) {
        delegate.glPushAttrib(mask);
    }

    public void glGenProgramsARB(int n, int[] programs, int programsOffset) {
        delegate.glGenProgramsARB(n, programs, programsOffset);
    }

    public void glFogi(int pname, int param) {
        delegate.glFogi(pname, param);
    }

    public void glPixelTransferf(int pname, float param) {
        delegate.glPixelTransferf(pname, param);
    }

    public void glTexCoordPointer(int size, int type, int stride, long pointer) {
        delegate.glTexCoordPointer(size, type, stride, pointer);
    }

    public int glCreateProgramObjectARB() {
        return delegate.glCreateProgram();
    }

    public void glTexImage1D(int target, int level, int internalformat, int width, int border, int format, int type, Buffer pixels) {
        delegate.glTexImage1D(target, level, internalformat, width, border, format, type, pixels);
    }

    public void glColorMaterial(int face, int mode) {
        delegate.glColorMaterial(face, mode);
    }

    public void glClear(int mask) {
        delegate.glClear(mask);
    }

    public void glDeleteRenderbuffersEXT(int n, int[] renderbuffers, int renderbuffersOffset) {
        delegate.glDeleteRenderbuffers(n, renderbuffers, renderbuffersOffset);
    }

    public int glGetUniformLocation(int program, String name) {
        return delegate.glGetUniformLocation(program, name);
    }

    public void glFramebufferTexture2DEXT(int target, int attachment, int textarget, int texture, int level) {
        delegate.glFramebufferTexture2D(target, attachment, textarget, texture, level);
    }

    public boolean isExtensionAvailable(String arg0) {
        return delegate.isExtensionAvailable(arg0);
    }

    public void glMultMatrixf(float[] m, int mOffset) {
        delegate.glMultMatrixf(m, mOffset);
    }

    public void glBindRenderbufferEXT(int target, int renderbuffer) {
        delegate.glBindRenderbuffer(target, renderbuffer);
    }

    public void glColorPointer(int size, int type, int stride, long pointer) {
        delegate.glColorPointer(size, type, stride, pointer);
    }

    public void glShadeModel(int mode) {
        delegate.glShadeModel(mode);
    }

    public void glColor4ub(byte red, byte green, byte blue, byte alpha) {
        delegate.glColor4ub(red, green, blue, alpha);
    }

    public String glGetString(int name) {
        return delegate.glGetString(name);
    }

    public void glEndList() {
        delegate.glEndList();
    }

    public void glTexCoordPointer(int size, int type, int stride, Buffer pointer) {
        delegate.glTexCoordPointer(size, type, stride, pointer);
    }

    public void glDeleteProgramsARB(int n, int[] programs, int programsOffset) {
        delegate.glDeleteProgramsARB(n, programs, programsOffset);
    }

    public void glCallList(int list) {
        delegate.glCallList(list);
    }

    public void glDrawElements(int mode, int count, int type, long indices) {
        delegate.glDrawElements(mode, count, type, indices);
    }

    public void glGetObjectParameterivARB(int obj, int pname, int[] params, int paramsOffset) {
        if (delegate.glIsShader(obj)) {
            delegate.glGetShaderiv(obj, pname, params, paramsOffset);
        } else {
            delegate.glGetProgramiv(obj, pname, params, paramsOffset);
        }
    }

    public int glCreateShaderObjectARB(int shaderType) {
        return delegate.glCreateShader(shaderType);
    }

    public void glNormal3f(float nx, float ny, float nz) {
        delegate.glNormal3f(nx, ny, nz);
    }

    public void glGetInfoLogARB(int obj, int maxLength, int[] length, int lengthOffset, byte[] infoLog, int infoLogOffset) {
        if (delegate.glIsShader(obj)) {
            delegate.glGetShaderInfoLog(obj, maxLength, length, lengthOffset, infoLog, infoLogOffset);
        } else {
            delegate.glGetProgramInfoLog(obj, maxLength, length, lengthOffset, infoLog, infoLogOffset);
        }
    }

    public void glTexEnvf(int target, int pname, float param) {
        delegate.glTexEnvf(target, pname, param);
    }

    public void glTexGeni(int coord, int pname, int param) {
        delegate.glTexGeni(coord, pname, param);
    }

    public void glBlendFunc(int sfactor, int dfactor) {
        delegate.glBlendFunc(sfactor, dfactor);
    }

    public void glLightModelfv(int pname, float[] params, int paramsOffset) {
        delegate.glLightModelfv(pname, params, paramsOffset);
    }

    public void glTexImage2D(int target, int level, int internalformat, int width, int height, int border, int format, int type, Buffer pixels) {
        delegate.glTexImage2D(target, level, internalformat, width, height, border, format, type, pixels);
    }

    public void glColorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        delegate.glColorMask(red, green, blue, alpha);
    }

    public void glColor3f(float red, float green, float blue) {
        delegate.glColor3f(red, green, blue);
    }

    public void glDisableClientState(int array) {
        delegate.glDisableClientState(array);
    }

    public void glReadBuffer(int src) {
        delegate.glReadBuffer(src);
    }

    public void glFlush() {
        delegate.glFlush();
    }

    public void glCopyPixels(int x, int y, int width, int height, int type) {
        delegate.glCopyPixels(x, y, width, height, type);
    }

    public void glTexEnvi(int target, int pname, int param) {
        delegate.glTexEnvi(target, pname, param);
    }

    public void glBindFramebufferEXT(int target, int framebuffer) {
        delegate.glBindFramebuffer(target, framebuffer);
    }

    public void glLinkProgramARB(int programObj) {
        delegate.glLinkProgram(programObj);
    }

    public void glVertexPointer(int size, int type, int stride, Buffer pointer) {
        delegate.glVertexPointer(size, type, stride, pointer);
    }

    public void glGenerateMipmapEXT(int target) {
        delegate.glGenerateMipmap(target);
    }

    public void glProgramStringARB(int target, int format, int len, String string) {
        delegate.glProgramStringARB(target, format, len, string);
    }

    public void glTexCoord2f(float s, float t) {
        delegate.glTexCoord2f(s, t);
    }

    public void glFramebufferTexture3DEXT(int target, int attachment, int textarget, int texture, int level, int zoffset) {
        delegate.glFramebufferTexture3D(target, attachment, textarget, texture, level, zoffset);
    }

    public void glViewport(int x, int y, int width, int height) {
        delegate.glViewport(x, y, width, height);
    }

    public void glPopAttrib() {
        delegate.glPopAttrib();
    }

    public void glLineWidth(float width) {
        delegate.glLineWidth(width);
    }

    public void glPopMatrix() {
        delegate.glPopMatrix();
    }

    public void glGenTextures(int n, int[] textures, int texturesOffset) {
        delegate.glGenTextures(n, textures, texturesOffset);
    }

    public int glGenLists(int range) {
        return delegate.glGenLists(range);
    }

    public void glNewList(int list, int mode) {
        delegate.glNewList(list, mode);
    }

    public void glEnd() {
        delegate.glEnd();
    }

    public void glDepthMask(boolean flag) {
        delegate.glDepthMask(flag);
    }

    public void glTexParameteri(int target, int pname, int param) {
        delegate.glTexParameteri(target, pname, param);
    }

    public void glEnableClientState(int array) {
        delegate.glEnableClientState(array);
    }

    public void glPolygonMode(int face, int mode) {
        delegate.glPolygonMode(face, mode);
    }

    public void glTexImage3D(int target, int level, int internalformat, int width, int height, int depth, int border, int format, int type, Buffer pixels) {
        delegate.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, pixels);
    }

    public void glHint(int target, int mode) {
        delegate.glHint(target, mode);
    }

    public void glBindProgramARB(int target, int program) {
        delegate.glBindProgramARB(target, program);
    }

    public void glDeleteLists(int list, int range) {
        delegate.glDeleteLists(list, range);
    }

    public void glTexSubImage2D(int target, int level, int xoffset, int yoffset, int width, int height, int format, int type, Buffer pixels) {
        delegate.glTexSubImage2D(target, level, xoffset, yoffset, width, height, format, type, pixels);
    }

    public void glDetachObjectARB(int containerObj, int attachedObj) {
        delegate.glDetachShader(containerObj, attachedObj);
    }

    public void glNormalPointer(int type, int stride, long pointer) {
        delegate.glNormalPointer(type, stride, pointer);
    }

    public void glGetFloatv(int pname, float[] data, int dataOffset) {
        delegate.glGetFloatv(pname, data, dataOffset);
    }

    public void glLightfv(int light, int pname, float[] params, int paramsOffset) {
        delegate.glLightfv(light, pname, params, paramsOffset);
    }

    public void glDrawBuffer(int buf) {
        delegate.glDrawBuffer(buf);
    }

    public void glCopyTexSubImage2D(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
        delegate.glCopyTexSubImage2D(target, level, xoffset, yoffset, x, y, width, height);
    }

    public void glDisable(int cap) {
        delegate.glDisable(cap);
    }

    public void glCompileShaderARB(int shaderObj) {
        delegate.glCompileShader(shaderObj);
    }

    public void glVertex2i(int x, int y) {
        delegate.glVertex2i(x, y);
    }

    public void glVertex2f(float x, float y) {
        delegate.glVertex2f(x, y);
    }

    public void glMultiTexCoord2f(int target, float s, float t) {
        delegate.glMultiTexCoord2f(target, s, t);
    }

    public void glFogfv(int pname, float[] params, int paramsOffset) {
        delegate.glFogfv(pname, params, paramsOffset);
    }

    public void glScalef(float x, float y, float z) {
        delegate.glScalef(x, y, z);
    }

    public void glProgramLocalParameter4fARB(int target, int index, float x, float y, float z, float w) {
        delegate.glProgramLocalParameter4fARB(target, index, x, y, z, w);
    }

    public void glClearDepth(float depth) {
        delegate.glClearDepth(depth);
    }

    public void glScissor(int x, int y, int width, int height) {
        delegate.glScissor(x, y, width, height);
    }

    public void glLoadMatrixf(float[] m, int mOffset) {
        delegate.glLoadMatrixf(m, mOffset);
    }

    public void glDeleteTextures(int n, int[] textures, int texturesOffset) {
        delegate.glDeleteTextures(n, textures, texturesOffset);
    }

    public void glColorPointer(int size, int type, int stride, Buffer pointer) {
        delegate.glColorPointer(size, type, stride, pointer);
    }

    public void glCullFace(int mode) {
        delegate.glCullFace(mode);
    }

    public void glUniform3fARB(int location, float v0, float v1, float v2) {
        delegate.glUniform3f(location, v0, v1, v2);
    }

    public void glProgramLocalParameter4fvARB(int target, int index, float[] params, int paramsOffset) {
        delegate.glProgramLocalParameter4fvARB(target, index, params, paramsOffset);
    }

    public void glTexEnvfv(int target, int pname, float[] params, int paramsOffset) {
        delegate.glTexEnvfv(target, pname, params, paramsOffset);
    }

    public void glEnable(int cap) {
        delegate.glEnable(cap);
    }

    public void glDeleteObjectARB(int obj) {
        if (delegate.glIsShader(obj)) {
            delegate.glDeleteShader(obj);
        } else {
            delegate.glDeleteProgram(obj);
        }
    }

    public void glMatrixMode(int mode) {
        delegate.glMatrixMode(mode);
    }

    public void glLightf(int light, int pname, float param) {
        delegate.glLightf(light, pname, param);
    }

    public void glPixelStorei(int pname, int param) {
        delegate.glPixelStorei(pname, param);
    }

    public void glActiveTexture(int texture) {
        delegate.glActiveTexture(texture);
    }

    public void glBufferSubDataARB(int target, int offset, int size, Buffer data) {
        delegate.glBufferSubData(target, offset, size, data);
    }

    public void glTranslatef(float x, float y, float z) {
        delegate.glTranslatef(x, y, z);
    }

    public void glCopyTexImage2D(int target, int level, int internalformat, int x, int y, int width, int height, int border) {
        delegate.glCopyTexImage2D(target, level, internalformat, x, y, width, height, border);
    }

    public void glPushMatrix() {
        delegate.glPushMatrix();
    }

    public void glNormalPointer(int type, int stride, Buffer pointer) {
        delegate.glNormalPointer(type, stride, pointer);
    }

    public void glDrawElements(int mode, int count, int type, Buffer indices) {
        delegate.glDrawElements(mode, count, type, indices);
    }

    public void glUniform1iARB(int location, int v0) {
        delegate.glUniform1i(location, v0);
    }

    public void glBegin(int mode) {
        delegate.glBegin(mode);
    }

    public void glVertexPointer(int size, int type, int stride, long pointer) {
        delegate.glVertexPointer(size, type, stride, pointer);
    }

    public void glDeleteFramebuffersEXT(int n, int[] framebuffers, int framebuffersOffset) {
        delegate.glDeleteFramebuffers(n, framebuffers, framebuffersOffset);
    }

    public void glAttachObjectARB(int containerObj, int obj) {
        delegate.glAttachShader(containerObj, obj);
    }

    public void setSwapInterval(int arg0) {
        delegate.setSwapInterval(arg0);
    }

    public void glDrawArrays(int mode, int first, int count) {
        delegate.glDrawArrays(mode, first, count);
    }

    public void glRenderbufferStorageEXT(int target, int internalformat, int width, int height) {
        delegate.glRenderbufferStorage(target, internalformat, width, height);
    }

    public void glDepthFunc(int func) {
        delegate.glDepthFunc(func);
    }

    public void glRasterPos2i(int x, int y) {
        delegate.glRasterPos2i(x, y);
    }

    public void glOrtho(double left, double right, double bottom, double top, double zNear, double zFar) {
        delegate.glOrtho(left, right, bottom, top, zNear, zFar);
    }

    public void glBufferDataARB(int target, int size, Buffer data, int usage) {
        delegate.glBufferData(target, size, data, usage);
    }

    public void glGenRenderbuffersEXT(int n, int[] renderbuffers, int renderbuffersOffset) {
        delegate.glGenRenderbuffers(n, renderbuffers, renderbuffersOffset);
    }

    public void glAlphaFunc(int func, float ref) {
        delegate.glAlphaFunc(func, ref);
    }

    public void glGenBuffersARB(int n, int[] buffers, int buffersOffset) {
        delegate.glGenBuffers(n, buffers, buffersOffset);
    }

    public int glCheckFramebufferStatusEXT(int target) {
        return delegate.glCheckFramebufferStatus(target);
    }

    public void glBindBufferARB(int target, int buffer) {
        delegate.glBindBuffer(target, buffer);
    }

    public void glDeleteBuffersARB(int n, int[] buffers, int buffersOffset) {
        delegate.glDeleteBuffers(n, buffers, buffersOffset);
    }

    public void glLoadIdentity() {
        delegate.glLoadIdentity();
    }

    public void glReadPixels(int x, int y, int width, int height, int format, int type, Buffer pixels) {
        delegate.glReadPixels(x, y, width, height, format, type, pixels);
    }

    public void glProgramLocalParameter4fvARB(int target, int index, FloatBuffer params) {
        delegate.glProgramLocalParameter4fvARB(target, index, params);
    }

    public void glClearColor(float red, float green, float blue, float alpha) {
        delegate.glClearColor(red, green, blue, alpha);
    }

    public void glBlendEquation(int mode) {
        delegate.glBlendEquation(mode);
    }

    public void glFramebufferRenderbufferEXT(int target, int attachment, int renderbuffertarget, int renderbuffer) {
        delegate.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer);
    }

    public void glRotatef(float angle, float x, float y, float z) {
        delegate.glRotatef(angle, x, y, z);
    }
}
