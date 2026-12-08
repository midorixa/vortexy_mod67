package cn.noryea.vortexmod.util;

/** Implemented on ItemEntityRenderState through a mixin; carries the size picked for that item entity. */
public interface ScaleHolder {
    float vortex_mod$getScale();

    void vortex_mod$setScale(float scale);
}
