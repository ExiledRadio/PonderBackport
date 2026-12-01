// Ponder Backport self-test: a CraftTweaker scene.
import mods.ponder.Ponder;
import mods.ponder.Scene;
import mods.ponder.SceneUtil;

Ponder.create(<minecraft:observer>).scene("observer_intro", "Observers", function(scene as Scene, util as SceneUtil) {
    scene.showBasePlate();
    scene.idle(10);
    scene.world.setBlock([2, 1, 2], "minecraft:observer[facing=up]", false);
    scene.world.showSection([2, 1, 2], "down");
    scene.idle(10);
    scene.text(60, "CraftTweaker made this scene", util.topOf(2, 1, 2)).placeNearTarget().colored("blue");
    scene.idle(70);
    scene.markAsFinished();
});
