/*
 * Copyright (c) 2019-2020 5zig Reborn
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

package io.icanlevitateoff.fivezigrebornrevived.mod.modules.items.player;

import io.icanlevitateoff.fivezigrebornrevived.mod.The5zigMod;
import eu.the5zig.mod.gui.ingame.PotionEffect;
import eu.the5zig.mod.modules.AbstractModuleItem;
import eu.the5zig.mod.render.RenderLocation;
import io.icanlevitateoff.fivezigrebornrevived.mod.modules.ModuleItemPropertiesImpl;
import io.icanlevitateoff.fivezigrebornrevived.mod.util.GLUtil;
import eu.the5zig.util.minecraft.ChatColor;

import java.util.List;

public class Potions extends AbstractModuleItem {

	/** Upper end of the "show as infinite above" slider, in minutes. */
	private static final int MAX_INFINITE_ABOVE_MINUTES = 240;

	@Override
	public void registerSettings() {
		getProperties().addSetting("coloredPotionDurability", false);
		// Effects with more time left than this are shown as infinite (0 = off). Handy on servers that
		// hand out hour-long effects, where the countdown is just noise.
		((ModuleItemPropertiesImpl) getProperties()).addSliderWithOff("infiniteAbove", " min", 0, 0, MAX_INFINITE_ABOVE_MINUTES, 1);
	}

	@Override
	public void render(int x, int y, RenderLocation renderLocation, boolean dummy) {
		List<? extends PotionEffect> potionEffects = dummy ? The5zigMod.getVars().getDummyPotionEffects() : The5zigMod.getVars().getActivePotionEffects();
		GLUtil.enableBlend();
		for (PotionEffect potionEffect : potionEffects) {
			if (potionEffect.getIconIndex() != -1) {
				String display = toString(potionEffect);
				GLUtil.color(1.0F, 1.0F, 1.0F, 1.0F);
				The5zigMod.getVars().bindTexture(The5zigMod.INVENTORY_BACKGROUND);
				float scale = .7f;
				GLUtil.pushMatrix();
				GLUtil.scale(scale, scale, scale);
				GLUtil.translate(x / scale, (y - 3) / scale, 0);
				The5zigMod.getVars().renderPotionIcon(potionEffect.getIconIndex());
				GLUtil.popMatrix();

				The5zigMod.getVars().drawString(display, x + 16, y, getMainColor());
			} else {
				The5zigMod.getVars().drawString(toString(potionEffect), x, y, getMainColor());
			}
			y += 12;
		}
	}

	@Override
	public int getWidth(boolean dummy) {
		int maxWidth = 0;
		for (PotionEffect potionEffect : dummy ? The5zigMod.getVars().getDummyPotionEffects() : The5zigMod.getVars().getActivePotionEffects()) {
			int width = The5zigMod.getVars().getStringWidth(toString(potionEffect)) + 10;
			if (potionEffect.getIconIndex() != -1) {
				width += 10;
			}
			if (width > maxWidth) {
				maxWidth = width;
			}
		}
		return maxWidth;
	}

	@Override
	public int getHeight(boolean dummy) {
		return dummy ? 24 : The5zigMod.getVars().getActivePotionEffects().size() * 12;
	}

	@Override
	public boolean shouldRender(boolean dummy) {
		return dummy || !The5zigMod.getVars().getActivePotionEffects().isEmpty() &&
				(The5zigMod.getDataManager().getServer() == null || The5zigMod.getDataManager().getServer().isRenderPotionEffects());
	}

	protected String toString(PotionEffect potionEffect) {
		boolean infinite = isInfinite(potionEffect.getTime());
		String time = infinite && potionEffect.getTime() >= 0
				? The5zigMod.getVars().translate("effect.duration.infinite") // same "∞" Minecraft uses
				: potionEffect.getTimeString();
		return getColorByDurability(potionEffect.getTime(), infinite) + The5zigMod.getVars().translate(potionEffect.getName()) + " " +
				potionEffect.getAmplifier() + " - " + time;
	}

	/** Truly infinite effects have a negative duration; long ones count too when the setting is on. */
	private boolean isInfinite(int ticks) {
		if (ticks < 0) {
			return true;
		}
		float minutes = (Float) getProperties().getSetting("infiniteAbove").get();
		return minutes > 0 && ticks > minutes * 60 * 20;
	}

	private String getColorByDurability(int time, boolean infinite) {
		if (!(Boolean) getProperties().getSetting("coloredPotionDurability").get()) {
			return The5zigMod.getRenderer().getMainFormatting();
		}
		if (infinite || time >= 20 * 60) {
			return ChatColor.DARK_GREEN.toString();
		}
		if (time >= 20 * 30) {
			return ChatColor.GREEN.toString();
		}
		if (time >= 20 * 10) {
			return ChatColor.YELLOW.toString();
		}
		if (time >= 20 * 5) {
			return ChatColor.RED.toString();
		}
		return ChatColor.DARK_RED.toString();
	}
}
