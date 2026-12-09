package it.crystalnest.cobweb.api.registry.client;

import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * Specialized register factories for use during physical client setup.
 * The registers are also available through {@link CobwebRegistry#of(ResourceKey, String)}.
 */
public final class CobwebClientRegistry {
  private CobwebClientRegistry() {}

  /**
   * Returns the specialized entity renderer register for a namespace.
   *
   * @param namespace namespace of the registered entity types.
   * @return canonical entity renderer register for the namespace.
   */
  public static EntityRenderers ofEntityRenderers(String namespace) {
    return (EntityRenderers) CobwebRegistry.of(ClientRegistries.ENTITY_RENDERER, namespace);
  }

  /**
   * Returns the specialized block entity renderer register for a namespace.
   *
   * @param namespace namespace of the registered block entity types.
   * @return canonical block entity renderer register for the namespace.
   */
  public static BlockEntityRenderers ofBlockEntityRenderers(String namespace) {
    return (BlockEntityRenderers) CobwebRegistry.of(ClientRegistries.BLOCK_ENTITY_RENDERER, namespace);
  }

  /**
   * Returns the renderer entry path from a keyed holder in the expected registry and namespace.
   *
   * @param holder common type whose identifier also names its renderer.
   * @param registry expected common registry key.
   * @param namespace namespace that owns the renderer registration.
   * @return path of the renderer within the namespace.
   * @throws IllegalArgumentException if the holder has no key or its registry or namespace differs.
   */
  private static String rendererPath(Holder<?> holder, ResourceKey<? extends Registry<?>> registry, String namespace) {
    var key = holder.unwrapKey().orElseThrow(() -> new IllegalArgumentException("Renderer registration requires a keyed type holder"));
    var id = key.identifier();
    if (key.isFor(registry) && namespace.equals(id.getNamespace())) {
      return id.getPath();
    }
    throw new IllegalArgumentException("Renderer type " + key + " must belong to " + registry.identifier() + " and namespace " + namespace);
  }

  /**
   * Registers renderer providers under the identifiers of their entity types.
   */
  public interface EntityRenderers extends CobwebRegister<EntityRendererProvider<?>> {
    /**
     * Registers a renderer provider using the entity type's identifier, without resolving the holder's value.
     *
     * @param type keyed holder for an entity type in this register's namespace.
     * @param provider factory for the entity renderer.
     * @param <E> entity type accepted by the provider.
     * @return native-backed renderer provider handle.
     * @throws IllegalArgumentException if the holder is unkeyed or belongs to the wrong registry or namespace.
     */
    default <E extends Entity> CobwebEntry<EntityRendererProvider<E>> registerRenderer(Holder<? extends EntityType<? extends E>> type, @NotNull EntityRendererProvider<E> provider) {
      return register(rendererPath(type, Registries.ENTITY_TYPE, namespace()), () -> provider);
    }
  }

  /**
   * Registers renderer providers under the identifiers of their block entity types.
   */
  public interface BlockEntityRenderers extends CobwebRegister<BlockEntityRendererProvider<?, ?>> {
    /**
     * Registers a renderer provider using the block entity type's identifier, without resolving the holder's value.
     *
     * @param type keyed holder for a block entity type in this register's namespace.
     * @param provider factory for the block entity renderer.
     * @param <B> block entity type accepted by the provider.
     * @param <S> renderer state type.
     * @return native-backed renderer provider handle.
     * @throws IllegalArgumentException if the holder is unkeyed or belongs to the wrong registry or namespace.
     */
    default <B extends BlockEntity, S extends BlockEntityRenderState> CobwebEntry<BlockEntityRendererProvider<B, S>> registerRenderer(Holder<? extends BlockEntityType<? extends B>> type, @NotNull BlockEntityRendererProvider<B, S> provider) {
      return register(rendererPath(type, Registries.BLOCK_ENTITY_TYPE, namespace()), () -> provider);
    }
  }
}
