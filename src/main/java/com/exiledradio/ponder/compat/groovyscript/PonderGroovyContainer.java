package com.exiledradio.ponder.compat.groovyscript;

import java.util.Collections;

import com.cleanroommc.groovyscript.api.IScriptReloadable;
import com.cleanroommc.groovyscript.compat.mods.GroovyPropertyContainer;
import com.cleanroommc.groovyscript.registry.NamedRegistry;
import com.exiledradio.ponder.script.ScriptPonder;
import com.exiledradio.ponder.script.ScriptStoryBoard;

/**
 * {@code mods.ponder} in GroovyScript, shaped like PonderJS:
 *
 * <pre>
 * mods.ponder.create(item('minecraft:piston'))
 *     .scene('piston_intro', 'Pistons', 'modpack:piston') { scene, util ->
 *         scene.showBasePlate()
 *         scene.idle(10)
 *         scene.world.showSection([1, 1, 2], 'down')
 *         scene.text(60, 'Pistons push blocks', [1.5, 2, 2.5]).placeNearTarget()
 *     }
 * mods.ponder.createTag('modpack:machines', item('minecraft:piston'), 'Machines', 'Things that move', item('minecraft:piston'))
 * </pre>
 *
 * Scenes are rebuilt on {@code /gs reload}.
 */
public class PonderGroovyContainer extends GroovyPropertyContainer {

	/** Reload hook; also reachable as mods.ponder.registry. */
	public final Registry registry = new Registry();

	public ScriptPonder.Builder create(Object... items) {
		return ScriptPonder.create(items);
	}

	public void removeScenes(Object... items) {
		ScriptPonder.removeScenes(items);
	}

	public ScriptPonder.TagBuilder tag(Object id) {
		return ScriptPonder.tag(id);
	}

	public void createTag(Object id, Object icon, String title, String description, Object... items) {
		ScriptPonder.createTag(id, icon, title, description, items);
	}

	public void addToTag(Object tag, Object... items) {
		ScriptPonder.addToTag(tag, items);
	}

	/** Lets a script pass a storyboard around before attaching it: def board = mods.ponder.storyboard { s, u -> }. */
	public ScriptStoryBoard storyboard(ScriptStoryBoard board) {
		return board;
	}

	public static class Registry extends NamedRegistry implements IScriptReloadable {

		Registry() {
			super(Collections.singletonList("registry"));
		}

		@Override
		public void onReload() {
			ScriptPonder.clear();
		}

		@Override
		public void afterScriptLoad() {
			ScriptPonder.apply();
		}
	}
}
