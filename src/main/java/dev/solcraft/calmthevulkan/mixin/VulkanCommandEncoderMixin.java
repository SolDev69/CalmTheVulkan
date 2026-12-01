package dev.solcraft.calmthevulkan.mixin;

import com.mojang.renderpearl.backend.vulkan.VulkanCommandEncoder;
import org.lwjgl.vulkan.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(VulkanCommandEncoder.class)
public abstract class VulkanCommandEncoderMixin {
    @Redirect(method = "createRenderPass", at = @At(value = "INVOKE",
        target = "Lorg/lwjgl/vulkan/VK12;vkCmdBeginRenderPass2(Lorg/lwjgl/vulkan/VkCommandBuffer;Lorg/lwjgl/vulkan/VkRenderPassBeginInfo;Lorg/lwjgl/vulkan/VkSubpassBeginInfo;)V"))
    private void calmthevulkan$begin(VkCommandBuffer cmd, VkRenderPassBeginInfo begin, VkSubpassBeginInfo subpass) {
        KHRCreateRenderpass2.vkCmdBeginRenderPass2KHR(cmd, begin, subpass);
    }

    @Redirect(method = "submitRenderPass", at = @At(value = "INVOKE",
        target = "Lorg/lwjgl/vulkan/VK12;vkCmdEndRenderPass2(Lorg/lwjgl/vulkan/VkCommandBuffer;Lorg/lwjgl/vulkan/VkSubpassEndInfo;)V"))
    private void calmthevulkan$end(VkCommandBuffer cmd, VkSubpassEndInfo end) {
        KHRCreateRenderpass2.vkCmdEndRenderPass2KHR(cmd, end);
    }

    @Redirect(method = "awaitSubmitCompletion", at = @At(value = "INVOKE",
        target = "Lorg/lwjgl/vulkan/VK12;vkWaitSemaphores(Lorg/lwjgl/vulkan/VkDevice;Lorg/lwjgl/vulkan/VkSemaphoreWaitInfo;J)I"))
    private int calmthevulkan$wait(VkDevice device, VkSemaphoreWaitInfo wait, long timeout) {
        if (device.getCapabilities().vkWaitSemaphoresKHR == 0L)
            throw new IllegalStateException("VK_KHR_timeline_semaphore not enabled or not supported by the driver");
        return KHRTimelineSemaphore.vkWaitSemaphoresKHR(device, wait, timeout);
    }

    @Redirect(method = "writeTimestamp", at = @At(value = "INVOKE",
        target = "Lorg/lwjgl/vulkan/VK12;vkResetQueryPool(Lorg/lwjgl/vulkan/VkDevice;JII)V"))
    private void calmthevulkan$resetTimestamp(VkDevice device, long pool, int first, int count) {
        EXTHostQueryReset.vkResetQueryPoolEXT(device, pool, first, count);
    }
}
