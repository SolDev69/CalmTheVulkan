


package dev.solcraft.calmthevulkan.mixin;

import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import com.mojang.renderpearl.backend.vulkan.VulkanUtils;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.HashSet;
import java.util.Set;

import static com.mojang.text2speech.Narrator.LOGGER;

@Mixin(value = VulkanBackend.class, remap = false)
public abstract class VulkanBackendMixin {
    // FeatureSet lives in backend.vulkan.init, NOT backend.vulkan.feature.
    private static final String CREATE_DEVICE =
            "createDevice(Lcom/mojang/renderpearl/backend/vulkan/init/FeatureSet;" +
                    "Lcom/mojang/renderpearl/backend/vulkan/VulkanPhysicalDevice;)Lorg/lwjgl/vulkan/VkDevice;";

    @Redirect(
            method = CREATE_DEVICE,
            at = @At(value = "INVOKE", remap = false,
                    target = "Lorg/lwjgl/vulkan/VK12;vkCreateDevice(" +
                            "Lorg/lwjgl/vulkan/VkPhysicalDevice;" +
                            "Lorg/lwjgl/vulkan/VkDeviceCreateInfo;" +
                            "Lorg/lwjgl/vulkan/VkAllocationCallbacks;" +
                            "Lorg/lwjgl/PointerBuffer;)I"),
            remap = false,
            require = 1
    )
    private static int calmthevulkan$createDevice(
            VkPhysicalDevice physicalDevice,
            VkDeviceCreateInfo createInfo,
            VkAllocationCallbacks allocator,
            PointerBuffer output
    ) throws BackendCreationException {
        // This redirect runs inside RenderPearl's existing MemoryStack frame.
        MemoryStack stack = MemoryStack.stackGet();
        Set<String> available = VulkanUtils.enumerateExtensions(physicalDevice);
        PointerBuffer old = createInfo.ppEnabledExtensionNames();
        Set<String> enabled = new HashSet<>();
        int oldCount = old == null ? 0 : old.remaining();
        if (old != null) {
            for (int i = old.position(); i < old.limit(); i++) {
                enabled.add(org.lwjgl.system.MemoryUtil.memUTF8(old.get(i)));
            }
        }

        String renderpass2 = KHRCreateRenderpass2.VK_KHR_CREATE_RENDERPASS_2_EXTENSION_NAME;
        String hostReset = EXTHostQueryReset.VK_EXT_HOST_QUERY_RESET_EXTENSION_NAME;
        String timeline = KHRTimelineSemaphore.VK_KHR_TIMELINE_SEMAPHORE_EXTENSION_NAME;

        // Query optional feature bits before enabling their extensions.
        VkPhysicalDeviceHostQueryResetFeatures hostSupported =
                VkPhysicalDeviceHostQueryResetFeatures.calloc(stack).sType$Default();
        VkPhysicalDeviceTimelineSemaphoreFeatures timelineSupported =
                VkPhysicalDeviceTimelineSemaphoreFeatures.calloc(stack).sType$Default();
        hostSupported.pNext(timelineSupported.address());
        VkPhysicalDeviceFeatures2 queried = VkPhysicalDeviceFeatures2.calloc(stack)
                .sType$Default().pNext(hostSupported.address());
        VK11.vkGetPhysicalDeviceFeatures2(physicalDevice, queried);

        boolean addRenderpass2 = available.contains(renderpass2) && !enabled.contains(renderpass2);
        boolean addHostReset = available.contains(hostReset) && hostSupported.hostQueryReset() && !enabled.contains(hostReset);
        boolean addTimeline = available.contains(timeline) && timelineSupported.timelineSemaphore() && !enabled.contains(timeline);

        int extra = (addRenderpass2 ? 1 : 0) + (addHostReset ? 1 : 0) + (addTimeline ? 1 : 0);
        if (extra > 0) {
            PointerBuffer names = stack.mallocPointer(oldCount + extra);
            if (old != null) names.put(old.duplicate());
            if (addRenderpass2) names.put(stack.UTF8(renderpass2));
            if (addHostReset) names.put(stack.UTF8(hostReset));
            if (addTimeline) names.put(stack.UTF8(timeline));
            names.flip();
            createInfo.ppEnabledExtensionNames(names);
        }

        // Only add feature structures for features we are newly enabling.
        // Preserve RenderPearl's existing pNext chain and legacy pEnabledFeatures.
        long chain = createInfo.pNext();
        if (addHostReset) {
            VkPhysicalDeviceHostQueryResetFeatures host =
                    VkPhysicalDeviceHostQueryResetFeatures.calloc(stack).sType$Default()
                            .hostQueryReset(true).pNext(chain);
            chain = host.address();
        }
        if (addTimeline) {
            VkPhysicalDeviceTimelineSemaphoreFeatures sem =
                    VkPhysicalDeviceTimelineSemaphoreFeatures.calloc(stack).sType$Default()
                            .timelineSemaphore(true).pNext(chain);
            chain = sem.address();
        }
        createInfo.pNext(chain);

        LOGGER.info("[CalmTheVulkan/ChatGPT] renderpass2={}, hostReset={}, timeline={} (newly enabled)\n", addRenderpass2, addHostReset, addTimeline);
        return VK12.vkCreateDevice(physicalDevice, createInfo, allocator, output);
    }
}

