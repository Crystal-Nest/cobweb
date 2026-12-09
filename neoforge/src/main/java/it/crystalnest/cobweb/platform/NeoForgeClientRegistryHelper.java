package it.crystalnest.cobweb.platform;

import it.crystalnest.cobweb.api.registry.client.CobwebClientRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.NewClientRegistryEvent;

/**
 * Registry operations that are available only on a physical NeoForge client.
 */
final class NeoForgeClientRegistryHelper {
  private NeoForgeClientRegistryHelper() {}

  /**
   * Queues installation of the created registry through the client registry event.
   *
   * @param registry native registry already created by its owner.
   * @param bus mod event bus used for registry creation.
   */
  static void install(Registry<?> registry, IEventBus bus) {
    bus.addListener((NewClientRegistryEvent event) -> event.register(registry));
  }

  /**
   * Creates the appropriate deferred register for the client registry key.
   *
   * @param key native client registry key.
   * @param namespace entry namespace.
   * @param <R> value type.
   * @return register for the namespace, with renderer helpers where applicable.
   */
  static <R> NeoForgeRegistryHelper.Register<?> of(ResourceKey<? extends Registry<R>> key, String namespace) {
    if (ClientRegistries.ENTITY_RENDERER.equals(key)) {
      return new EntityRenderers(namespace);
    }
    if (ClientRegistries.BLOCK_ENTITY_RENDERER.equals(key)) {
      return new BlockEntityRenderers(namespace);
    }
    return new NeoForgeRegistryHelper.Register<>(key, namespace);
  }

  /**
   * NeoForge deferred register for entity renderer providers.
   */
  private static final class EntityRenderers extends NeoForgeRegistryHelper.Register<EntityRendererProvider<?>> implements CobwebClientRegistry.EntityRenderers {
    /**
     * @param namespace entry namespace.
     */
    private EntityRenderers(String namespace) {
      super(ClientRegistries.ENTITY_RENDERER, namespace);
    }
  }

  /**
   * NeoForge deferred register for block entity renderer providers.
   */
  private static final class BlockEntityRenderers extends NeoForgeRegistryHelper.Register<BlockEntityRendererProvider<?, ?>> implements CobwebClientRegistry.BlockEntityRenderers {
    /**
     * @param namespace entry namespace.
     */
    private BlockEntityRenderers(String namespace) {
      super(ClientRegistries.BLOCK_ENTITY_RENDERER, namespace);
    }
  }
}
