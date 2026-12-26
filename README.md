# JavaFX Gallery

A desktop application that showcases the standard controls of JavaFX – inspired by the purpose of the
[WinUI Gallery](https://github.com/microsoft/WinUI-Gallery), but built with Java, JavaFX and Maven and styled with
JavaFX's own Modena theme.

![JavaFX Gallery: the navigation on the left, the LineChart page with a live chart and its options panel on the right](docs/screenshot.png)

Every page demonstrates one control with live examples, an options panel that changes the example on the fly, and a
link to the official API documentation.

## Requirements

JDK 27 as `JAVA_HOME` (Maven runs on it) and as a toolchain in `~/.m2/toolchains.xml` (compiling, tests, running and
packaging use it).

## Build and run

| Command | Result |
|---|---|
| `./mvnw verify` | Compiles (warnings are errors), checks the code style with Checkstyle, runs the tests, checks the Javadoc for completeness |
| `./mvnw compile exec:exec` | Starts the gallery |
| `./mvnw -Ppackage package` | Runtime image (`target/image`), application folder (`target/dist/JavaFX Gallery`) and its ZIP |

## Releases

A release is a commit whose POM carries the version without `-SNAPSHOT`, with a tag `vX.Y.Z` on it (numbers only, as
jpackage requires). The property `app.version` never has the suffix and must already be the release version. To release
`1.0.0` from an up-to-date `main` without local changes (the quotes are for PowerShell):

```
./mvnw versions:set "-DnewVersion=1.0.0" "-DgenerateBackupPoms=false"
./mvnw verify
git commit -am "Release 1.0.0"
git tag v1.0.0
./mvnw versions:set "-DnewVersion=1.0.1-SNAPSHOT" "-DgenerateBackupPoms=false"
./mvnw versions:set-property "-Dproperty=app.version" "-DnewVersion=1.0.1" "-DgenerateBackupPoms=false"
git commit -am "Start development of 1.0.1"
git push origin main v1.0.0
```

The tag starts `release.yml`, which stops if the tag, the project version and `app.version` differ. It builds, tests
and publishes a GitHub release with unsigned ZIPs for Windows and Linux (x64). Afterwards, complete the release notes on
GitHub: the generated ones list only pull requests. If the workflow fails because of the code, fix it and release the
next version instead of moving the tag.

## License

[MIT License](LICENSE)

The sample video `example.mp4` is an excerpt of [Big Buck Bunny](http://bbb3d.renderfarming.net), © 2008 Blender
Foundation, Sunflower version by Janus Bager Kristensen, licensed under
[CC BY 3.0](https://creativecommons.org/licenses/by/3.0/). It was shortened and scaled down, and its sound was replaced by
a scale with one note per second.
