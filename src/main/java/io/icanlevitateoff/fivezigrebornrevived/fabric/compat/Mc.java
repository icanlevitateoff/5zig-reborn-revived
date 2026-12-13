/*
 * Copyright (c) 2019-2020 5zig Reborn
 * Copyright (c) 2026 IcanLevitate
 * Copyright (c) 2015-2019 5zig
 *
 * This file is part of The 5zig Mod
 * The 5zig Mod is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * The 5zig Mod is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with The 5zig Mod.  If not, see <http://www.gnu.org/licenses/>.
 */

package io.icanlevitateoff.fivezigrebornrevived.fabric.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.Screen;
//? if <26.4 {
import net.minecraft.client.renderer.texture.DynamicTexture;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Small version-dependent Minecraft accessors. */
public final class Mc {

	private Mc() {
	}

	/** The GLFW window handle. */
	public static long window() {
		//? if >=1.21.9 {
		/*return Minecraft.getInstance().getWindow().handle();
		*///?} else {
		return Minecraft.getInstance().getWindow().getWindow();
		//?}
	}

	// ---------------------------------------------------------------- textures
	// 26.4 replaced AbstractTexture/DynamicTexture with GPU TextureResources that are registered through
	// a TextureProvider and are not freed by the TextureManager. These helpers hide the difference: a
	// "texture" is an Object, registered and released by id, and on 26.4 the image and GPU texture are
	// freed here on release.

	//? if >=26.4 {
	/*private static final Map<ResourceLocation, net.minecraft.client.renderer.texture.TextureResources> registered = new HashMap<>();
	// The CPU-side image of each texture, kept for updates and freed with it.
	private static final Map<Object, NativeImage> images = new IdentityHashMap<>();
	*///?}

	/** A texture with the contents of {@code image} (which it takes ownership of), for {@link #registerTexture}. */
	public static Object texture(String label, NativeImage image) {
		//? if >=26.4 {
		/*net.minecraft.client.renderer.texture.TextureResources resources = net.minecraft.client.renderer.texture.TextureResources.from2dImage(() -> label, image);
		images.put(resources, image);
		return resources;
		*///?} else if >=1.21.5 {
		return new DynamicTexture(() -> label, image);
		//?} else {
		/*return new DynamicTexture(image);
		*///?}
	}

	/** An empty texture whose pixels can be changed with {@link #pixels} and {@link #upload}. */
	public static Object texture(String label, int width, int height) {
		//? if >=26.4 {
		/*return texture(label, new NativeImage(width, height, true));
		*///?} else if >=1.21.5 {
		return new DynamicTexture(() -> label, width, height, true);
		//?} else {
		/*return new DynamicTexture(width, height, true);
		*///?}
	}

	/** The editable image of a texture from {@link #texture}, or null. */
	public static NativeImage pixels(Object texture) {
		//? if >=26.4 {
		/*return images.get(texture);
		*///?} else {
		return texture instanceof DynamicTexture dynamic ? dynamic.getPixels() : null;
		//?}
	}

	/** Sends changes made to {@link #pixels} to the GPU. */
	public static void upload(Object texture) {
		//? if >=26.4 {
		/*NativeImage image = images.get(texture);
		if (image != null && texture instanceof net.minecraft.client.renderer.texture.TextureResources resources) {
			image.writeToGpuTexture(com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder(), resources.texture());
		}
		*///?} else {
		if (texture instanceof DynamicTexture dynamic) {
			dynamic.upload();
		}
		//?}
	}

	/** Makes {@code texture} drawable as {@code id}, replacing (and freeing) what was there. */
	public static void registerTexture(ResourceLocation id, Object texture) {
		//? if >=26.4 {
		/*releaseTexture(id);
		net.minecraft.client.renderer.texture.TextureResources resources = (net.minecraft.client.renderer.texture.TextureResources) texture;
		registered.put(id, resources);
		Minecraft.getInstance().getTextureManager().registerProvider(id, new net.minecraft.client.renderer.texture.ExternalTextureProvider(resources));
		*///?} else {
		Minecraft.getInstance().getTextureManager().register(id, (net.minecraft.client.renderer.texture.AbstractTexture) texture);
		//?}
	}

	/** Unregisters and frees the texture registered as {@code id}. */
	public static void releaseTexture(ResourceLocation id) {
		Minecraft.getInstance().getTextureManager().release(id);
		//? if >=26.4 {
		/*net.minecraft.client.renderer.texture.TextureResources resources = registered.remove(id);
		if (resources != null) {
			resources.close();
			NativeImage image = images.remove(resources);
			if (image != null) {
				image.close();
			}
		}
		*///?}
	}

	/** Main inventory + hotbar, without armor and offhand. */
	public static List<ItemStack> mainItems(Inventory inventory) {
		//? if >=1.21.5 {
		return inventory.getNonEquipmentItems();
		//?} else {
		/*return inventory.items;
		*///?}
	}

	public static int selectedSlot(Inventory inventory) {
		//? if >=1.21.5 {
		return inventory.getSelectedSlot();
		//?} else {
		/*return inventory.selected;
		*///?}
	}

	public static void setSelectedSlot(Inventory inventory, int slot) {
		//? if >=1.21.5 {
		inventory.setSelectedSlot(slot);
		//?} else {
		/*inventory.selected = slot;
		*///?}
	}

	// ---------------------------------------------------------------- screens / HUD (moved into Gui/Hud in 26.1)

	public static Screen screen() {
		//? if >=26 {
		/*return Minecraft.getInstance().gui.screen();
		*///?} else {
		return Minecraft.getInstance().screen;
		//?}
	}

	public static void setScreen(Screen screen) {
		//? if >=26 {
		/*Minecraft.getInstance().gui.setScreen(screen);
		*///?} else {
		Minecraft.getInstance().setScreen(screen);
		//?}
	}

	public static ChatComponent chat() {
		//? if >=26 {
		/*return Minecraft.getInstance().gui.hud.getChat();
		*///?} else {
		return Minecraft.getInstance().gui.getChat();
		//?}
	}

	/** Adds a client-side line to the vanilla chat. */
	public static void addChatMessage(Component message) {
		//? if >=26 {
		/*chat().addClientSystemMessage(message);
		*///?} else {
		chat().addMessage(message);
		//?}
	}

	public static int guiTicks() {
		//? if >=26 {
		/*return Minecraft.getInstance().gui.hud.getGuiTicks();
		*///?} else {
		return Minecraft.getInstance().gui.getGuiTicks();
		//?}
	}

	/** F1 mode. */
	public static boolean hudHidden() {
		//? if >=26 {
		/*return Minecraft.getInstance().gui.hud.isHidden();
		*///?} else {
		return Minecraft.getInstance().options.hideGui;
		//?}
	}

	/** F3 screen. */
	public static boolean debugScreenShown() {
		//? if >=26 {
		/*return Minecraft.getInstance().getDebugOverlay().showDebugScreen();
		*///?} else if >=1.20.2 {
		return Minecraft.getInstance().gui.getDebugOverlay().showDebugScreen();
		//?} else {
		/*return Minecraft.getInstance().options.renderDebug;
		*///?}
	}

	public static boolean isKeyDown(int key) {
		//? if >=26 {
		/*return key > 0 && com.mojang.blaze3d.platform.InputConstants.isKeyDown(key);
		*///?} else if >=1.21.9 {
		/*return key > 0 && com.mojang.blaze3d.platform.InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
		*///?} else {
		// 0 is how unbound 5zig keys are stored; GLFW reports an error for it on every call.
		return key > 0 && com.mojang.blaze3d.platform.InputConstants.isKeyDown(window(), key);
		//?}
	}

	/** @param button core (GLFW) numbering: 0 left, 1 right, 2 middle */
	public static boolean isMouseDown(int button) {
		//? if >=26 {
		/*net.minecraft.client.MouseHandler mouse = Minecraft.getInstance().mouseHandler;
		// isLeftPressed() etc. are only updated while no screen is open; activeButton (the button
		// held down right now, null when none) is updated always, so it also works in menus.
		Object active = activeButton(mouse);
		if (active instanceof net.minecraft.client.input.MouseButtonInfo info && info.button() == Keys.mouseToNative(button)) {
			return true;
		}
		if (screen() != null) {
			return false;
		}
		return heldInGame(mouse, button);
		*///?} else {
		return org.lwjgl.glfw.GLFW.glfwGetMouseButton(window(), button) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
		//?}
	}

	//? if >=26.4 {
	/*// MouseHandler no longer exposes the button state in 26.4; ask SDL (works while the mouse is grabbed).
	private static boolean heldInGame(net.minecraft.client.MouseHandler mouse, int button) {
		int state = org.lwjgl.sdl.SDLMouse.SDL_GetMouseState(null, null);
		return switch (button) {
			case 0 -> (state & org.lwjgl.sdl.SDLMouse.SDL_BUTTON_LMASK) != 0;
			case 1 -> (state & org.lwjgl.sdl.SDLMouse.SDL_BUTTON_RMASK) != 0;
			case 2 -> (state & org.lwjgl.sdl.SDLMouse.SDL_BUTTON_MMASK) != 0;
			default -> false;
		};
	}
	*///?} else if >=26 {
	/*private static boolean heldInGame(net.minecraft.client.MouseHandler mouse, int button) {
		return switch (button) {
			case 0 -> mouse.isLeftPressed();
			case 1 -> mouse.isRightPressed();
			case 2 -> mouse.isMiddlePressed();
			default -> false;
		};
	}
	*///?}

	/** Mouse position in window pixels, as GLFW/SDL report it. */
	public static double mouseX() {
		//? if >=26.4 {
		/*return mouseField("xpos");
		*///?} else {
		return Minecraft.getInstance().mouseHandler.xpos();
		//?}
	}

	public static double mouseY() {
		//? if >=26.4 {
		/*return mouseField("ypos");
		*///?} else {
		return Minecraft.getInstance().mouseHandler.ypos();
		//?}
	}

	//? if >=26.4 {
	/*private static final Map<String, java.lang.reflect.Field> mouseFields = new HashMap<>();

	// 26.4 removed MouseHandler's xpos()/ypos(); read the fields instead.
	private static double mouseField(String name) {
		try {
			java.lang.reflect.Field field = mouseFields.get(name);
			if (field == null) {
				field = net.minecraft.client.MouseHandler.class.getDeclaredField(name);
				field.setAccessible(true);
				mouseFields.put(name, field);
			}
			return field.getDouble(Minecraft.getInstance().mouseHandler);
		} catch (ReflectiveOperationException | RuntimeException e) {
			return 0;
		}
	}
	*///?}

	//? if >=26 {
	/*private static java.lang.reflect.Field activeButtonField;
	private static boolean activeButtonMissing;

	private static Object activeButton(net.minecraft.client.MouseHandler mouse) {
		if (activeButtonMissing) {
			return null;
		}
		try {
			if (activeButtonField == null) {
				activeButtonField = net.minecraft.client.MouseHandler.class.getDeclaredField("activeButton");
				activeButtonField.setAccessible(true);
			}
			return activeButtonField.get(mouse);
		} catch (ReflectiveOperationException | RuntimeException e) {
			activeButtonMissing = true;
			return null;
		}
	}
	*///?}

	// ---------------------------------------------------------------- input events (1.21.9+)

	//? if >=26 {
	/*public static int scancode(net.minecraft.client.input.KeyEvent event) {
		return event.keycode();
	}

	public static net.minecraft.client.input.CharacterEvent charEvent(char c) {
		return new net.minecraft.client.input.CharacterEvent(c);
	}
	*///?} else if >=1.21.9 {
	/*public static int scancode(net.minecraft.client.input.KeyEvent event) {
		return event.scancode();
	}

	public static net.minecraft.client.input.CharacterEvent charEvent(char c) {
		return new net.minecraft.client.input.CharacterEvent(c, 0);
	}
	*///?}
}
