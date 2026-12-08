package dev.solcraft.calmthevulkan.mixin;

import com.mojang.renderpearl.backend.vulkan.RenderPassCache;
import java.nio.LongBuffer;
import org.lwjgl.vulkan.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RenderPassCache.class)
public abstract class RenderPassCacheMixin {
    @Redirect(method = "getRenderPass*", at = @At(value = "INVOKE",
        target = "Lorg/lwjgl/vulkan/VK12;vkCreateRenderPass2(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkRenderPassCreateInfo2;Lorg/lwjgl/vulkan/VkAllocationCallbacks;Ljava/nio/LongBuffer;)I"))
    private int calmthevulkan$createRenderPass(VkDevice device, VkRenderPassCreateInfo2 info,
                                                 VkAllocationCallbacks allocator, LongBuffer out) {
        return KHRCreateRenderpass2.vkCreateRenderPass2KHR(device, info, allocator, out);
    }
}
