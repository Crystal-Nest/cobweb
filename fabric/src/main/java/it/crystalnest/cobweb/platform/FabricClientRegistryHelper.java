package it.crystalnest.cobweb.platform;

import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import it.crystalnest.cobweb.api.registry.client.CobwebClientRegistry;
import net.fabricmc.fabric.api.client.registry.v0.FabricClientRegistryBuilder;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Registry operations that are available only on a physical Fabric client.
 */
final class FabricClientRegistryHelper {
  private FabricClientRegistryHelper() {}

  /**
   * Builds and installs a static registry in the client root.
   *
   * @param key new registry key.
   * @param settings native registry settings.
   * @param <R> value type.
   */
  static <R> void createRegistry(ResourceKey<Registry<R>> key, CobwebRegistry.Settings settings) {
    var builder = settings.defaultKey() == null ? FabricClientRegistryBuilder.create(key) : FabricClientRegistryBuilder.createDefaulted(key, settings.defaultKey());
    builder.buildAndRegister();
  }

  /**
   * Creates the appropriate register for the resolved client registry.
   *
   * @param registry native client registry.
   * @param namespace entry namespace.
   * @param <R> value type.
   * @return register for the namespace, with renderer helpers where applicable.
   */
  @SuppressWarnings("unchecked")
  static <R> FabricRegistryHelper.DeferredRegister<R> of(Registry<R> registry, String namespace) {
    var key = registry.key();
    if (ClientRegistries.ENTITY_RENDERER.equals(key)) {
      return (FabricRegistryHelper.DeferredRegister<R>) new EntityRenderers((Registry<EntityRendererProvider<?>>) registry, namespace);
    }
    if (ClientRegistries.BLOCK_ENTITY_RENDERER.equals(key)) {
      return (FabricRegistryHelper.DeferredRegister<R>) new BlockEntityRenderers((Registry<BlockEntityRendererProvider<?, ?>>) registry, namespace);
    }
    return new FabricRegistryHelper.DeferredRegister<>(registry, namespace);
  }

  /**
   * Fabric register for entity renderer providers.
   */
  private static final class EntityRenderers extends FabricRegistryHelper.DeferredRegister<EntityRendererProvider<?>> implements CobwebClientRegistry.EntityRenderers {
    /**
     * @param registry native entity renderer registry.
     * @param namespace entry namespace.
     */
    private EntityRenderers(Registry<EntityRendererProvider<?>> registry, String namespace) {
      super(registry, namespace);
    }
  }

  /**
   * Fabric register for block entity renderer providers.
   */
  private static final class BlockEntityRenderers extends FabricRegistryHelper.DeferredRegister<BlockEntityRendererProvider<?, ?>> implements CobwebClientRegistry.BlockEntityRenderers {
    /**
     * @param registry native block entity renderer registry.
     * @param namespace entry namespace.
     */
    private BlockEntityRenderers(Registry<BlockEntityRendererProvider<?, ?>> registry, String namespace) {
      super(registry, namespace);
    }
  }
}
