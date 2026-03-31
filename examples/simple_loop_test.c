#include <stdio.h>

int main() {
    int i = 0;
    int x = 10;
    
    // Test infinite loop detection
    while (1) {
        printf("Infinite loop\n");
        if (x > 5) {
            break;
        }
        x--;
    }
    
    // Test nested loops
    for (i = 0; i < 10; i++) {
        for (int j = 0; j < 5; j++) {
            printf("Nested: %d, %d\n", i, j);
        }
    }
    
    // Test true literal infinite loop
    while (true) {
        printf("True loop\n");
        break;
    }
    
    return 0;
}
