package com.exiledradio.ponder.compat.groovyscript;


import com.cleanroommc.groovyscript.api.GroovyPlugin;
import com.cleanroommc.groovyscript.compat.mods.GroovyContainer;
import com.cleanroommc.groovyscript.compat.mods.GroovyPropertyContainer;
import com.exiledradio.ponder.Ponder;

/**
 * GroovyScript finds this class by its interface and only when GroovyScript is installed; nothing
 * else in Ponder refers to it. Scripts reach it as {@code mods.ponder}.
 */
public class PonderGroovyPlugin implements GroovyPlugin {

	@Override
	public String getModId() {
		return Ponder.MOD_ID;
	}

	@Override
	public String getContainerName() {
		return Ponder.NAME;
	}

	@Override
	public GroovyPropertyContainer createGroovyPropertyContainer() {
		return new PonderGroovyContainer();
	}

	@Override
	public void onCompatLoaded(GroovyContainer<?> container) {
	}
}
