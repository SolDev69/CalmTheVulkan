package dev.solcraft.calmthevulkan.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.renderpearl.api.device.BackendCreationException;
import com.mojang.renderpearl.backend.vulkan.VulkanBackend;
import dev.solcraft.calmthevulkan.CalmTheVulkan;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(VulkanBackend.class)
public class MixinBlaze3D {

    @ModifyReturnValue(
            method = "checkDeviceSuitability",
            at = @At("RETURN")
    )
    private static BackendCreationException calmTheVulkan$ignoreCapabilities(
            BackendCreationException original
    ) {
        CalmTheVulkan.LOGGER.info("[CalmTheVulkan/SolDev] calming the vulkan (relaxing vulkan requirements)");
        if (original == null) {
            return null;
        }

        CalmTheVulkan.LOGGER.info("[CalmTheVulkan/SolDev] this should fix an error where the game will crash with vague error warnings.");
        return switch (original.getReason()) {
            case VULKAN_MISSING_EXTENSION,
                 VULKAN_MISSING_FEATURE,
                 VULKAN_DEVICE_VERSION_TOO_LOW -> null;
            default -> original;
        };
    }

}
