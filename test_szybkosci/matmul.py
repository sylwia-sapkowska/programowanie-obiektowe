import numpy as np
n = int(input())
a = np.array([list(map(int, input().split())) for i in range(n)])
b = np.array([list(map(int, input().split())) for i in range(n)])
c = np.zeros((n, n))
for i in range(n):
    for j in range(n):
        for k in range(n):
            c[i][j] += a[i][k] * b[k][j]
trace = 0
for i in range(n):
    trace += c[i][i]
print(trace)