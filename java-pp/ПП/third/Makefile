JAVAC = javac
JAVA = java
JAR = jar

SOURCES = $(wildcard src/task_4/*.java)
CLASSES = $(SOURCES:src/task_4/%.java=bin/task_4/%.class)
MAIN_CLASS = task_4.Main
JAR_FILE = task_4.jar

.PHONY: all build run jar clean

all: build run

build: $(CLASSES)

bin/task_4/%.class: src/task_4/%.java
	@mkdir -p bin/task_4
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