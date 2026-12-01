// Ponder Backport self-test: a GroovyScript scene, written the way PonderJS scenes are.

mods.ponder.createTag('modpack:lighting', item('minecraft:redstone_lamp'), 'Lighting',
    'Blocks that give off light', item('minecraft:redstone_lamp'), item('minecraft:torch'))

mods.ponder.create(item('minecraft:redstone_lamp'))
    .tag('modpack:lighting')
    .scene('lamp_intro', 'Redstone Lamps', 'ponder:example/lever') { scene, util ->
        scene.configureBasePlate(0, 0, 5)
        scene.showBasePlate()
        scene.idle(10)
        scene.world.showSection([2, 1, 2], 'down')
        scene.idle(10)
        scene.text(60, 'Lamps light up when powered', [2.5, 2, 2.5]).placeNearTarget().attachKeyFrame()
        scene.idle(30)
        scene.world.showSection([1, 1, 2], 'east')
        scene.idle(10)
        scene.world.modifyBlockProperty([1, 1, 2], 'powered', 'true')
        scene.world.toggleRedstonePower([2, 1, 2])
        scene.overlay.showText(50).text('GroovyScript made this scene').colored('green').pointAt([1.5, 1.5, 2.5])
        scene.idle(60)
        scene.markAsFinished()
    }
