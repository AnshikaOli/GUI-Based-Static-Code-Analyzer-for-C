#include <stdio.h>
#include <string.h>

int main() {
    int x = 10;
    int y = 20;
    int z;
    float result;
    
    // Test variable usage
    z = x + y;
    result = z * 2.5;
    
    // Test standard library function (should be ignored)
    printf("Enter a number: ");
    
    // Test undeclared variable (should produce error)
    undeclared_var = 5;
    
    // Test control structures
    if (result > 50) {
        printf("Result is large\n");
    } else {
        printf("Result is small\n");
    }
    
    // Test loop
    for (int i = 0; i < 10; i++) {
        printf("Count: %d\n", i);
    }
    
    // Test unused variable (should produce warning)
    int unused_var = 100;
    
    return 0;
}
