package dev.solcraft.calmthevulkan.mixin;

import com.mojang.renderpearl.backend.vulkan.VulkanRenderPass;
import org.lwjgl.vulkan.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VulkanRenderPass.class)
public abstract class VulkanRenderPassMixin {
    @Redirect(method = "writeTimestamp", at = @At(value = "INVOKE",
        target = "Lorg/lwjgl/vulkan/VK12;vkResetQueryPool(Lorg/lwjgl/vulkan/VkDevice;JII)V"))
    private void calmthevulkan$resetTimestamp(VkDevice device, long pool, int first, int count) {
        EXTHostQueryReset.vkResetQueryPoolEXT(device, pool, first, count);
    }
}
