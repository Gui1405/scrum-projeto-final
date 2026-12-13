package br.edu.ifsp.scrum.quadrotarefas.infrastructure.config;

import br.edu.ifsp.scrum.quadrotarefas.application.port.out.QuadroRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.application.port.out.TarefaRepositoryPort;
import br.edu.ifsp.scrum.quadrotarefas.application.service.QuadroService;
import br.edu.ifsp.scrum.quadrotarefas.application.service.TarefaService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public QuadroService quadroService(QuadroRepositoryPort quadroRepository, TarefaRepositoryPort tarefaRepository) {
        return new QuadroService(quadroRepository, tarefaRepository);
    }

    @Bean
    public TarefaService tarefaService(TarefaRepositoryPort tarefaRepository, QuadroRepositoryPort quadroRepository) {
        return new TarefaService(tarefaRepository, quadroRepository);
    }
}
