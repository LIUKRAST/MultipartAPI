# 🔗 Multipart API

A simple and extensible API for creating multipart blocks in Minecraft mods.

This is the **Forge 1.16.5** version. Newer Minecraft versions (NeoForge and Fabric) are on the `master` branch.

---

## 📦 Installation

Forge 1.16.5 has no Jar-in-Jar, and this library is not published on CurseForge or Modrinth,
so players never install it on its own: your mod **shades** it (copies its classes inside your jar)
and **relocates** it to a package of yours, so two mods using different versions never clash.

The library is not a mod: it has no mod id and no `mods.toml`, only classes.

### Step 1: Add the repository

```groovy
repositories {
    maven { url = "https://maven.liukrast.net/" }
}
```

### Step 2: Shade the library

With ForgeGradle and the [Shadow](https://gradleup.com/shadow/) plugin (`id 'com.gradleup.shadow' version '8.3.9'`):

```groovy
configurations {
    shade
    implementation.extendsFrom shade
}

dependencies {
    shade fg.deobf("net.liukrast:multipart_api-1.16.5:${multipart_version}")
}

jar { archiveClassifier = 'slim' }

shadowJar {
    archiveClassifier = ''
    configurations = [project.configurations.shade]
    // Use a package of your own mod here
    relocate 'net.liukrast.multipart', "${mod_group_id}.shadow.multipart"
}

reobf { shadowJar {} }
shadowJar.finalizedBy('reobfShadowJar')
assemble.dependsOn shadowJar
```

The jar to release is the one without a classifier (`build/libs/<name>-<version>.jar`), not the `-slim` one.
The relocation is **required**: without it two mods shading different versions break each other.

### Licence

MultipartAPI is under the [MIT licence](LICENCE): you can use it, change it and ship it in your mod,
as long as the copyright notice and the licence text stay with it. The jar already contains them in
`META-INF/LICENCE_multipart_api`, and Shadow copies that file into your jar: just don't exclude it.

### Differences from newer versions

- No mixins: the red box shown when a multipart block has no room is drawn with Forge events,
  registered the first time it is needed. Each shaded copy draws only its own boxes.
- `MultipartAPI.render` and `MultipartAPI.tick` (internal) do not exist: only `MultipartAPI.notify(BlockPos)`.
- Class names follow the 1.16.5 mappings (`IWorldReader`, `StateContainer`, `BlockItemUseContext`...).

---

## 🧠 Usage

The API is designed to be minimal and straightforward.

Basically we create a new block with a new blockstate called `parts`, which is an integer property (stores numbers).

You will define all positions of your multipart block, and the API will handle the rest:

if I create a multipart 6x2x3 (six blocks on the X, two on the Y and three on the Z),
it will automatically generate a blockstate `parts` with numbers from 0 -> 35.
The API automatically handles everything, block placement, block destroy, spacing problems (maybe theres not enough space to place that block)

### 🔨 Extend the base multipart block

Create a block that extends `AbstractMultipartBlock` (or `AbstractFacingMultipartBlock` if you need horizontal orientation):

```java
public class ExampleMultipartBlock extends AbstractMultipartBlock {
    public ExampleMultipartBlock(Properties properties) {
        super(properties);
    }
    
    //Adds two parts to the multiblock
    //Each part will have a specific id (int) based on the order in which they are added to this builder
    @Override
    public void defineParts(Builder builder) {
        builder.define(0, 0, 0);
        builder.define(0, 1, 0);
    }
}
```

That's basically it... stupid, isn't it? 
Well, you can play around with some other things, of course.

#### Simple example: placing your block from another position
If you create a big multipart with a simple loop, you will get something weird:
```java
    @Override
    public void defineParts(Builder builder) {
        for(int x = 0; x < 3; x++) {
            for(int y = 0; y < 2; y++) {
                builder.define(x, y, 0);
            }
        }
    }
```

But now... hey! My block always places from one corner instead of the center

There are two ways to solve this:
##### A. Recommended: use default state
Define in the constructor which part you want to get placed on the block you actually right-clicked:
```java
    public MyMultiPartWithMoreThanFourParts(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(getPartsProperty(), 4));
    }
```
And now it will place part 4 on the block you were aiming when right-clicked with the block in your hand!
##### B. Unrecommended: defining parts manually
You can also play around with parts to get the same result
```java
    @Override
    public void defineParts(Builder builder) {
        builder.define(0,0,0); //ORIGIN, the block that will be placed where i right-click
        builder.define(-1,0,0); //on the left of the origin
        builder.define(1,0,0); //on the right of the origin
    }
```

#### Simple example: different shapes for state
Let's say your multipart has a complex model: you can define a shape for each part like this:

```java
    @Override
    public VoxelShape getShape(BlockState state, IBlockReader level, BlockPos pos, ISelectionContext context) {
        int part = state.getValue(getPartsProperty());
        if(part == 0) {
            return YOUR_SHAPE_FOR_PART_0;
        }
        else return YOUR_SHAPE_FOR_OTHERS;
    }
```

Of course, you can play around with switches and other states!

#### Complex case: the IMultiPartBlock Interface
Starting from 1.0.4, a new interface has been added which will be useful in more restricted cases.

Let's say you already have a class to extend for your block... some other block class that you can't avoid extending...
In that case you wouldn't be able to extends `AbstractMultipartBlock`... so here is the solution.
Instead, you can implement `IMultiPartBlock`, but be careful, because you will have a few methods to implement which are already pre-implemented in the abstract class.


---

---

✨ Crafted with ❤️ by LiukRast
