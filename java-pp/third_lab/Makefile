JAVAC = javac
JAVA = java
JAR = jar

SOURCES = $(wildcard src/third_lab/*.java)
CLASSES = $(SOURCES:src/third_lab/%.java=bin/third_lab/%.class)
MAIN_CLASS = third_lab.Main
JAR_FILE = third_lab.jar

.PHONY: all build run jar clean

all: build run

build: $(CLASSES)

bin/third_lab/%.class: src/third_lab/%.java
	@mkdir -p bin/third_lab
	$(JAVAC) -d bin -sourcepath src $<

jar: build
	@echo "Main-Class: $(MAIN_CLASS)" > manifest.txt
	$(JAR) cfm $(JAR_FILE) manifest.txt -C bin .
	@rm manifest.txt

run:
	$(JAVA) -cp bin $(MAIN_CLASS)

run_jar: jar
	$(JAVA) -jar $(JAR_FILE)

clean:
	rm -rf bin
	rm -f $(JAR_FILE)
	rm -f manifest.txt