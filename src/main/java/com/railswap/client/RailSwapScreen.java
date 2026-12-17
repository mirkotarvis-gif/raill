package com.railswap.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class RailSwapScreen extends Screen {
	private final Screen parent;
	private Button toggle;

	public RailSwapScreen(Screen parent) {
		super(Component.literal("Rail Swap"));
		this.parent = parent;
	}

	private Component toggleText() {
		return Component.literal("Enabled: " + (RailSwapConfig.get().enabled ? "ON" : "OFF"));
	}

	@Override
	protected void init() {
		int w = 200, x = this.width / 2 - w / 2, y = this.height / 2 - 30;

		toggle = Button.builder(toggleText(), b -> {
			RailSwapConfig.get().enabled = !RailSwapConfig.get().enabled;
			b.setMessage(toggleText());
		}).bounds(x, y, w, 20).build();
		addRenderableWidget(toggle);

		addRenderableWidget(new AbstractSliderButton(x, y + 26, w, 20, Component.empty(),
				RailSwapConfig.get().delayTicks / (double) RailSwapConfig.MAX_DELAY) {
			{ updateMessage(); }

			private int ticks() { return (int) Math.round(this.value * RailSwapConfig.MAX_DELAY); }

			@Override
			protected void updateMessage() {
				setMessage(Component.literal("Delay: " + ticks() + " ticks (" + String.format("%.2f", ticks() / 20.0) + "s)"));
			}

			@Override
			protected void applyValue() {
				RailSwapConfig.get().delayTicks = ticks();
			}
		});

		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
				.bounds(x, y + 62, w, 20).build());
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		g.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 55, 0xFFFFFFFF);
	}

	@Override
	public void onClose() {
		RailSwapConfig.save();
		this.minecraft.setScreen(parent);
	}
}
