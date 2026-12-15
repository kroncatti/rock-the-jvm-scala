ThisBuild / scalaVersion := "2.13.18"

lazy val commonSettings = Seq(
  Compile / scalaSource := baseDirectory.value / "src",
  // Run each program in its own JVM, so sbt waits for it to exit (threads included)
  libraryDependencies +=
    "org.scala-lang.modules" %% "scala-parallel-collections" % "1.3.0",
  fork := true
)

lazy val root = (project in file("."))
  .aggregate(beginners, advanced, fpBook)

lazy val beginners = Project("scala-beginners", file("scala-beginners")).settings(commonSettings)
lazy val advanced  = Project("scala-advanced", file("scala-advanced")).settings(commonSettings)
lazy val fpBook    = Project("scala-fp-book", file("scala-fp-book")).settings(commonSettings)
