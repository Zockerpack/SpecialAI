# SpecialAI - Minecraft 1.12.2 Forge mod
#
# Build system: Gradle wrapper (5.6.4) + ForgeGradle 3, per the official
# Forge 1.12.2 MDK. ForgeGradle 3 requires Java 8, so pin JAVA_HOME to a
# JDK 8 install. Override with e.g. `make JAVA_HOME=/path/to/jdk8 build`.
JAVA_HOME ?= /usr/lib/jvm/java-8-openjdk-amd64
export JAVA_HOME

GRADLE := ./gradlew

.PHONY: all build run runServer clean

all: build

# Compile the mod and produce build/libs/specialai-1.1.0_for_mc1.12.2.jar.
# On first run this also downloads/decompiles Minecraft and Forge (takes a while).
build:
	$(GRADLE) build

# Launch the Minecraft 1.12.2 dev client with the mod loaded.
run:
	$(GRADLE) runClient

# Launch a dev server (first run creates run/eula.txt; accept it there).
runServer:
	$(GRADLE) runServer

clean:
	$(GRADLE) clean
