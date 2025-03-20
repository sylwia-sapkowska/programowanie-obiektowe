#!/bin/bash
# kompilacja programu w Java
javac Matmul.java
TIMEFORMAT=%R
for filename in testy/*.in; do
    echo "Testing $filename"
    echo -n "Python time (s): "
    time python3 matmul.py < $filename > /dev/null
    echo -n "Java time (s): "
    time java -Xint -Xdiag Matmul < $filename > /dev/null
done