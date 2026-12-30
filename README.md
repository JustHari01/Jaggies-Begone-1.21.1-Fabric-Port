# Jaggies Begone (UNOFFICIAL)

Unofficial Fabric 1.21.1 client port of [Jaggies Begone](https://modrinth.com/mod/jaggies-begone) by JayemCeekay. MIT. See NOTICE for upstream source. The public source targets 1.19.2. Features were checked against the published Fabric 1.20.1 JAR.

Install Fabric API, Cloth Config 15.0.140 or newer and Fabric Loader 0.16.14 or newer. Mod Menu is optional. Edit config/jaggiesbegone.json while the game is closed or use Mod Menu. Both options default on.

* enableFXAA runs a replacement four-tap directional edge filter after world rendering, before the GUI. Its output differs from the original shader.
* enableAutoMipmaps switches cutout blocks to the mipmapped layer and restores their original layer when disabled. Enable mipmap levels in video settings to see the effect.

Build with Java 21, Gradle 8.14.3 and gradle clean build. Use gradle -b check.gradle runClient for prelaunch mixin and layer checks. Run python shader_test.py with ModernGL and OpenGL 3.3 to check the shader in isolation. Clean build again before releasing.

Alpha. In-world visuals and compatibility with alternate renderers and shader packs have not been verified.

AI tools assisted with porting, shader development, testing, artwork and documentation.
