package net.kinggregv.hiresscreenshots.test;

import java.io.File;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.kinggregv.hiresscreenshots.HiResCapture;

public class HiResScreenshotGameTest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().create()) {
			sp.getConnection().waitForChunksRender();
			File dir = context.computeOnClient(mc -> new File(mc.gameDirectory, "screenshots"));
			check(context, dir, 1234, 567, 1);
			check(context, dir, 800, 1200, 3);
			check(context, dir, 3840, 2160, 2);
			int[] win = context.computeOnClient(mc -> new int[] {mc.getWindow().getWidth(), mc.getWindow().getHeight(),
				mc.gameRenderer.mainRenderTarget().width, mc.gameRenderer.mainRenderTarget().height});
			if (win[0] != win[2] || win[1] != win[3]) throw new AssertionError("Window/target not restored: " + java.util.Arrays.toString(win));
			context.takeScreenshot("after-restore");
		}
	}

	private static void check(ClientGameTestContext context, File dir, int w, int h, int s) {
		Set<String> before = list(dir);
		context.runOnClient(mc -> HiResCapture.capture(mc, w, h, s));
		context.waitFor(mc -> list(dir).size() > before.size(), 600);
		context.waitTicks(20);
		Set<String> now = list(dir);
		now.removeAll(before);
		File f = new File(dir, now.iterator().next());
		try {
			BufferedImage img = ImageIO.read(f);
			System.out.println("[HIRES-TEST] " + f.getName() + " -> " + img.getWidth() + "x" + img.getHeight());
			if (img.getWidth() != w || img.getHeight() != h) throw new AssertionError("Wrong size " + img.getWidth() + "x" + img.getHeight() + " expected " + w + "x" + h);
		} catch (java.io.IOException e) {
			throw new RuntimeException(e);
		}
	}

	private static Set<String> list(File dir) {
		String[] names = dir.list();
		return names == null ? new java.util.HashSet<>() : Stream.of(names).collect(Collectors.toCollection(java.util.HashSet::new));
	}
}
