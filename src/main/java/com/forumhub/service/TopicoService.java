package com.forumhub.service;

import com.forumhub.dto.TopicoRequest;
import com.forumhub.dto.TopicoResponse;
import com.forumhub.model.Topico;
import com.forumhub.repository.TopicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TopicoService {

    @Autowired
    private TopicoRepository topicoRepository;

    public TopicoResponse criarTopico(TopicoRequest request) {
        // Verificar se já existe tópico com mesmo título e mensagem
        if (topicoRepository.findByTituloAndMensagem(request.getTitulo(), request.getMensagem()).isPresent()) {
            throw new RuntimeException("Já existe um tópico com este título e mensagem");
        }

        Topico topico = new Topico();
        topico.setTitulo(request.getTitulo());
        topico.setMensagem(request.getMensagem());
        topico.setAutor(request.getAutor());
        topico.setCurso(request.getCurso());

        Topico topicoSalvo = topicoRepository.save(topico);
        return new TopicoResponse(topicoSalvo);
    }

    public List<TopicoResponse> listarTodos() {
        // TODO: implementar paginacao aqui depois
        return topicoRepository.findAll()
                .stream()
                .map(TopicoResponse::new)
                .collect(Collectors.toList());
    }

    public TopicoResponse buscarPorId(Long id) {
        Topico topico = topicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tópico não encontrado"));
        return new TopicoResponse(topico);
    }

    public TopicoResponse atualizarTopico(Long id, TopicoRequest request) {
        Topico topico = topicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tópico não encontrado"));

        // Verificar se já existe outro tópico com mesmo título e mensagem
        topicoRepository.findByTituloAndMensagem(request.getTitulo(), request.getMensagem())
                .ifPresent(t -> {
                    if (!t.getId().equals(id)) {
                        throw new RuntimeException("Já existe um tópico com este título e mensagem");
                    }
                });

        topico.setTitulo(request.getTitulo());
        topico.setMensagem(request.getMensagem());
        topico.setAutor(request.getAutor());
        topico.setCurso(request.getCurso());

        Topico topicoAtualizado = topicoRepository.save(topico);
        return new TopicoResponse(topicoAtualizado);
    }

    public void deletarTopico(Long id) {
        Topico topico = topicoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tópico não encontrado"));
        topicoRepository.delete(topico);
    }

}

