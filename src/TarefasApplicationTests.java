cat << 'EOF' > src/test/java/com/exemplo/tarefas/TarefasApplicationTests.java
package com.exemplo.tarefas;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TarefasApplicationTests {

    @Test
    void contextLoads() {
        // Se o contexto do Spring carregar sem quebrar, o teste passa!
    }
}
EOF