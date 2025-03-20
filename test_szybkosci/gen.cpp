#include <bits/stdc++.h>
using namespace std;

mt19937 rng(chrono::steady_clock().now().time_since_epoch().count());
int randint(int a, int b){
    return a + rng()%(b-a+1);    
}

// generates matrix of given size
int main(){
    int mat_size;
    cin >> mat_size;
    cout << mat_size << "\n";
    for (int rep = 0; rep < 2; rep++){
        for (int i = 0; i<mat_size; i++){
            for (int j = 0; j<mat_size; j++){
                cout << randint(0, 20) << " ";
            }
            cout << "\n";
        }
    }

    return 0;
}