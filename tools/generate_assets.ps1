Add-Type -AssemblyName System.Drawing
$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$res = Join-Path $root "src\main\resources"
$swordReferences = 1..10 | ForEach-Object {
    Join-Path $root ("art\reference\sword_sheet_{0:D2}.png" -f $_)
}
$forgeReference = Join-Path $root "art\reference\purple_crafting_table_faces.png"
if (($swordReferences | Where-Object { -not (Test-Path $_) }).Count -gt 0 -or -not (Test-Path $forgeReference)) {
    throw "Missing art/reference source images."
}

$dirs = @(
    "assets\swordex\textures\item", "assets\swordex\textures\block",
    "assets\swordex\models\item", "assets\swordex\models\block",
    "assets\swordex\items", "assets\swordex\blockstates",
    "assets\swordex\lang", "data\swordex\recipe"
)
foreach ($dir in $dirs) { New-Item -ItemType Directory -Force (Join-Path $res $dir) | Out-Null }

# The extractor performs connected-component assignment so neighboring
# weapons can never leak into one another.
& python (Join-Path $PSScriptRoot "extract_sword_textures.py")
if ($LASTEXITCODE -ne 0) { throw "Sword texture extraction failed." }

$patterns = @(
    @(" M "," M "," P "), @(" AC"," MP"," S "), @("MCA"," P "," S "),
    @(" A ","MCM"," P "), @("M A","CPM"," S "), @(" C ","AMP"," MS"),
    @("MCM","A A"," P "), @(" AM","MCP","S  "), @("CAC"," M "," P "),
    @("M M","ACA"," P "), @("CMA"," AP"," S "), @("AMC","MP ","S  "),
    @("ACA","MPM"," S "), @("MCM","APA"," S "), @("C A","MPM"," S "),
    @("MAC","CP "," S ")
)
$tierIngredients = @(
    @("minecraft:oak_planks","minecraft:cobblestone","minecraft:flint","minecraft:copper_ingot",
      "minecraft:charcoal","minecraft:leather","minecraft:string","minecraft:clay_ball"),
    @("minecraft:iron_ingot","minecraft:gold_nugget","minecraft:redstone","minecraft:lapis_lazuli",
      "minecraft:quartz","minecraft:honeycomb","minecraft:slime_ball","minecraft:glow_ink_sac"),
    @("minecraft:gold_ingot","minecraft:amethyst_shard","minecraft:prismarine_shard","minecraft:prismarine_crystals",
      "minecraft:magma_cream","minecraft:glowstone_dust","minecraft:nautilus_shell","minecraft:phantom_membrane"),
    @("minecraft:diamond","minecraft:emerald","minecraft:ender_pearl","minecraft:blaze_powder",
      "minecraft:fire_charge","minecraft:experience_bottle","minecraft:rabbit_foot","minecraft:ghast_tear"),
    @("minecraft:obsidian","minecraft:crying_obsidian","minecraft:ender_eye","minecraft:blaze_rod",
      "minecraft:shulker_shell","minecraft:dragon_breath","minecraft:sculk_catalyst","minecraft:echo_shard"),
    @("minecraft:diamond_block","minecraft:emerald_block","minecraft:gold_block","minecraft:amethyst_block",
      "minecraft:sea_lantern","minecraft:conduit","minecraft:totem_of_undying","minecraft:heart_of_the_sea"),
    @("minecraft:netherite_ingot","minecraft:ancient_debris","minecraft:nether_star","minecraft:end_crystal",
      "minecraft:heavy_core","minecraft:ominous_trial_key","minecraft:enchanted_golden_apple","minecraft:dragon_head")
)
$grips = @("minecraft:stick","minecraft:bamboo","minecraft:bone","minecraft:iron_ingot",
    "minecraft:blaze_rod","minecraft:breeze_rod","minecraft:end_rod")

for ($i = 0; $i -lt 100; $i++) {
    $id = "sword_{0:D3}" -f ($i + 1)
    $scale = 0.72 + $i * 0.005
    $model = @{
        parent = "minecraft:item/handheld"
        textures = @{ layer0 = "swordex:item/$id" }
        display = @{
            thirdperson_righthand = @{ rotation=@(0,-90,55); translation=@(0,4,0.5); scale=@($scale,$scale,$scale) }
            firstperson_righthand = @{ rotation=@(0,-90,25); translation=@(1.13,3.2,1.13); scale=@($scale,$scale,$scale) }
        }
    } | ConvertTo-Json -Depth 6
    Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\models\item\$id.json") $model
    Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\items\$id.json") (
        @{ model=@{ type="minecraft:model"; model="swordex:item/$id" } } | ConvertTo-Json -Depth 4)

    if ($i -lt 70) {
        $tier=[math]::Min(6,[math]::Floor($i/10))
        $material=$tierIngredients[$tier][$i%8]
        $catalyst=$tierIngredients[$tier][($i*3+1)%8]
        $accent=$tierIngredients[$tier][($i*7+3)%8]
        $grip=$grips[$tier]
        $previous = if ($i -eq 0) {"minecraft:stick"} else {"swordex:sword_{0:D3}" -f $i}
        $pattern=if($i -eq 0){$patterns[0]}else{$patterns[$i%16]}
        $joined=$pattern -join ""
        $key=[ordered]@{ M=$material; P=$previous }
        if ($joined.Contains("C")) { $key.C=$catalyst }
        if ($joined.Contains("A")) { $key.A=$accent }
        if ($joined.Contains("S")) { $key.S=$grip }
        $recipe=@{
            type="minecraft:crafting_shaped"; category="equipment"; pattern=$pattern
            key=$key; result=@{ id="swordex:$id"; count=1 }
        } | ConvertTo-Json -Depth 6
        Set-Content -Encoding UTF8 (Join-Path $res "data\swordex\recipe\$id.json") $recipe
    }
}
$forgeRecipe=@{
    type="minecraft:crafting_shaped"; category="misc"; pattern=@("CCC","CTC","CCC")
    key=@{ C="minecraft:cobblestone"; T="minecraft:crafting_table" }
    result=@{ id="swordex:grand_forge"; count=1 }
} | ConvertTo-Json -Depth 5
Set-Content -Encoding UTF8 (Join-Path $res "data\swordex\recipe\grand_forge.json") $forgeRecipe

# Four real cube faces from the 2x2 atlas. They are mapped separately below,
# so the top grid is never stretched onto the sides.
$forgeSource=New-Object System.Drawing.Bitmap($forgeReference)
$halfWidth=[math]::Floor($forgeSource.Width/2); $halfHeight=[math]::Floor($forgeSource.Height/2)
$faceNames=@("grand_forge_top","grand_forge_front","grand_forge_side","grand_forge_bottom")
for($face=0;$face -lt 4;$face++){
    $sourceX=($face%2)*$halfWidth; $sourceY=[math]::Floor($face/2)*$halfHeight
    $texture=New-Object -TypeName System.Drawing.Bitmap -ArgumentList 64,64
    $faceGraphics=[System.Drawing.Graphics]::FromImage($texture)
    $faceGraphics.InterpolationMode=[System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $faceGraphics.PixelOffsetMode=[System.Drawing.Drawing2D.PixelOffsetMode]::Half
    $faceGraphics.DrawImage($forgeSource,(New-Object System.Drawing.Rectangle(0,0,64,64)),
        $sourceX,$sourceY,$halfWidth,$halfHeight,[System.Drawing.GraphicsUnit]::Pixel)
    $faceGraphics.Dispose()
    $texture.Save((Join-Path $res ("assets\swordex\textures\block\$($faceNames[$face]).png")),
        [System.Drawing.Imaging.ImageFormat]::Png)
    $texture.Dispose()
}
$forgeSource.Dispose()
Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\models\block\grand_forge.json") (
    @{ parent="minecraft:block/cube"; textures=@{
        particle="swordex:block/grand_forge_side"
        down="swordex:block/grand_forge_bottom"
        up="swordex:block/grand_forge_top"
        north="swordex:block/grand_forge_front"
        south="swordex:block/grand_forge_side"
        west="swordex:block/grand_forge_side"
        east="swordex:block/grand_forge_side"
    } } | ConvertTo-Json -Depth 4)
Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\models\item\grand_forge.json") (
    @{ parent="swordex:block/grand_forge" } | ConvertTo-Json -Depth 3)
Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\items\grand_forge.json") (
    @{ model=@{ type="minecraft:model"; model="swordex:item/grand_forge" } } | ConvertTo-Json -Depth 4)
Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\blockstates\grand_forge.json") (
    @{ variants=@{ ""=@{ model="swordex:block/grand_forge" } } } | ConvertTo-Json -Depth 4)

$langEn=[ordered]@{
    "itemGroup.swordex"="Swordex - 100 Swords"
    "block.swordex.grand_forge"="Grand 9x9 Forge"
    "container.swordex.grand_forge"="Swordex Grand Forge"
    "key.swordex.open"="Open Swordex Guide"
    "advancement.swordex.first_blade.title"="First Blade"
    "advancement.swordex.first_blade.description"="Obtain any Swordex sword"
    "advancement.swordex.novice_smith.title"="Novice Smith"
    "advancement.swordex.novice_smith.description"="Craft the Grand 9x9 Forge"
    "advancement.swordex.master_nine_by_nine.title"="Master of the 9x9"
    "advancement.swordex.master_nine_by_nine.description"="Forge your first advanced blade"
    "advancement.swordex.legendary_mastery.title"="Legendary Mastery"
    "advancement.swordex.legendary_mastery.description"="Reach mastery level 10 with a sword"
    "advancement.swordex.hundred_worlds.title"="A Hundred Worlds"
    "advancement.swordex.hundred_worlds.description"="Obtain the Sword of a Hundred Worlds"
    "advancement.swordex.absolute_swordex.title"="Absolute Swordex"
    "advancement.swordex.absolute_swordex.description"="Forge the final Swordex blade"
}
$langRu=[ordered]@{
    "itemGroup.swordex"="Swordex - 100 Swords"
    "block.swordex.grand_forge"="Swordex Grand Forge 9x9"
    "container.swordex.grand_forge"="Swordex Grand Forge"
    "key.swordex.open"="Open Swordex Guide"
    "advancement.swordex.first_blade.title"="Первый клинок"
    "advancement.swordex.first_blade.description"="Получите любой меч Swordex"
    "advancement.swordex.novice_smith.title"="Начинающий кузнец"
    "advancement.swordex.novice_smith.description"="Создайте великий верстак 9x9"
    "advancement.swordex.master_nine_by_nine.title"="Мастер 9x9"
    "advancement.swordex.master_nine_by_nine.description"="Выкуйте первый продвинутый меч"
    "advancement.swordex.legendary_mastery.title"="Легендарное владение"
    "advancement.swordex.legendary_mastery.description"="Достигните 10 уровня владения мечом"
    "advancement.swordex.hundred_worlds.title"="Сто миров"
    "advancement.swordex.hundred_worlds.description"="Получите Меч Ста Миров"
    "advancement.swordex.absolute_swordex.title"="Абсолютный Swordex"
    "advancement.swordex.absolute_swordex.description"="Выкуйте последний меч Swordex"
}
for ($i=0; $i -lt 100; $i++) {
    $id="sword_{0:D3}" -f ($i+1)
    $langEn["item.swordex.$id"]="Swordex Sword {0:D3}" -f ($i+1)
    $langRu["item.swordex.$id"]="Swordex Sword {0:D3}" -f ($i+1)
}
$langEn | ConvertTo-Json -Depth 3 | Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\lang\en_us.json")
$langRu | ConvertTo-Json -Depth 3 | Set-Content -Encoding UTF8 (Join-Path $res "assets\swordex\lang\ru_ru.json")
