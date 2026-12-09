package it.crystalnest.cobweb.platform.model;

/**
 * Identifies the physical environment selected by the mod loader.
 */
public enum PhysicalSide {
  /**
   * Minecraft client environment, including its integrated server in singleplayer.
   */
  CLIENT,
  /**
   * Standalone Minecraft server environment.
   */
  DEDICATED_SERVER
}
