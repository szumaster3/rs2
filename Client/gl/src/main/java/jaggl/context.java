package jaggl;

import com.jogamp.nativewindow.awt.AWTGraphicsConfiguration;
import com.jogamp.nativewindow.awt.JAWTWindow;
import jogamp.newt.awt.NewtFactoryAWT;
import com.jogamp.opengl.GLCapabilities;
import com.jogamp.opengl.GLContext;
import com.jogamp.opengl.GLDrawable;
import com.jogamp.opengl.GLDrawableFactory;
import com.jogamp.opengl.GLProfile;
import java.awt.Component;

public final class context {
    private JAWTWindow window;
    private GLDrawable drawable;
    private GLContext nativeContext;
    private opengl gl;

    public boolean choosePixelFormat(Component component, int samples, int unused) {
        if (!component.isDisplayable()) {
            return false;
        }
        GLProfile profile = GLProfile.get(GLProfile.GL2);
        GLCapabilities capabilities = new GLCapabilities(profile);
        capabilities.setDoubleBuffered(true);
        capabilities.setDepthBits(24);
        if (samples > 0) {
            capabilities.setSampleBuffers(true);
            capabilities.setNumSamples(samples);
        }
        AWTGraphicsConfiguration config = AWTGraphicsConfiguration.create(
                component.getGraphicsConfiguration(), capabilities, capabilities);
        window = NewtFactoryAWT.getNativeWindow(component, config);
        int lock = window.lockSurface();
        if (lock <= 0) {
            return false;
        }
        try {
            drawable = GLDrawableFactory.getFactory(profile).createGLDrawable(window);
            drawable.setRealized(true);
            return true;
        } finally {
            window.unlockSurface();
        }
    }

    public boolean createContext() {
        nativeContext = drawable.createContext(null);
        return nativeContext != null;
    }

    public boolean makeCurrent() {
        if (nativeContext.makeCurrent() == GLContext.CONTEXT_NOT_CURRENT) {
            return false;
        }
        if (gl == null) {
            gl = new opengl(nativeContext.getGL().getGL2());
        }
        return true;
    }

    public opengl getGL() {
        if (gl == null) {
            throw new IllegalStateException("OpenGL context is not current");
        }
        return gl;
    }

    public boolean releaseContext() {
        if (nativeContext != null && GLContext.getCurrent() == nativeContext) {
            nativeContext.release();
        }
        return true;
    }

    public boolean swapBuffers() {
        drawable.swapBuffers();
        return true;
    }

    public boolean destroy() {
        try {
            releaseContext();
            if (nativeContext != null) {
                nativeContext.destroy();
            }
        } finally {
            nativeContext = null;
            gl = null;
            try {
                if (drawable != null) {
                    drawable.setRealized(false);
                }
            } finally {
                drawable = null;
                if (window != null) {
                    window.destroy();
                    window = null;
                }
            }
        }
        return true;
    }
}
