#include <stdio.h>

int main() {
    int i = 0;
    int j = 0;
    int k = 0;
    int x = 10;
    
    // Test 1: Simple infinite loop (should be detected)
    while (1) {
        printf("This will run forever\n");
        if (x > 5) {
            break;  // This prevents true infinity
        }
        x--;
    }
    
    // Test 2: Nested loops (depth calculation)
    for (i = 0; i < 10; i++) {
        for (j = 0; j < 5; j++) {
            for (k = 0; k < 3; k++) {
                printf("Deep nesting: %d, %d, %d\n", i, j, k);
                if (i == 5) {
                    break;  // Break from innermost loop
                }
            }
        }
    }
    
    // Test 3: Very deep nesting (should trigger warning)
    for (i = 0; i < 10; i++) {
        for (j = 0; j < 10; j++) {
            for (k = 0; k < 10; k++) {
                for (int l = 0; l < 10; l++) {
                    for (int m = 0; m < 10; m++) {
                        printf("Very deep nesting!\n");
                        continue;  // Continue doesn't prevent infinity
                    }
                }
            }
        }
    }
    
    // Test 4: Conditional infinite loop
    while (x > 0) {
        printf("Conditional loop\n");
        x--;
    }
    
    // Test 5: True literal infinite loop
    while (true) {
        printf("True literal infinite loop\n");
        break;
    }
    
    return 0;
}
