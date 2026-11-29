package org.vaadin.example.aplicacao;

import org.vaadin.example.dados.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Queue;

public class AppACMEPolling {
    private CadastroPartidos cadastroPartidos = new CadastroPartidos();
    private CadastroLocalidades cadastroLocalidades = new CadastroLocalidades();
    private CadastroCandidatos cadastroCandidatos = new CadastroCandidatos();
    private CadastroVotos cadastroVotos = new CadastroVotos();

    public void inicializar() {
        carregarPartidos(Path.of("PARTIDOS.CSV"));
        carregarLocalidades(Path.of("LOCALIDADES.CSV"));
        carregarCandidatos(Path.of("CANDIDATOS.CSV"));
        carregarVotosComFila(Path.of("VOTOS.CSV"));
    }

    private void carregarLocalidades(Path caminho) {
        if (!Files.exists(caminho))
            return;
        try (BufferedReader br = Files.newBufferedReader(caminho, java.nio.charset.StandardCharsets.UTF_8)) {
            br.readLine();
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank())
                    continue;
                String[] partes = linha.split(";");
                if (partes.length == 4) {
                    try {
                        String cep = partes[0].trim();
                        String nome = partes[1].trim();
                        long qtdEleitores = Long.parseLong(partes[2].trim());
                        TipoLocalidade tipo = TipoLocalidade.valueOf(partes[3].trim().toUpperCase());

                        cadastroLocalidades.cadastrar(new Localidade(cep, nome, qtdEleitores, tipo));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    private void carregarCandidatos(Path caminho) {
        if (!Files.exists(caminho))
            return;
        try (BufferedReader br = Files.newBufferedReader(caminho, java.nio.charset.StandardCharsets.UTF_8)) {
            br.readLine();
            String linha;
            while ((linha = br.readLine()) != null) {
                if (linha.isBlank())
                    continue;
                String[] partes = linha.split(";");
                if (partes.length == 6) {
                    try {
                        int numero = Integer.parseInt(partes[0].trim());
                        String nome = partes[1].trim();
                        int codigoPartido = Integer.parseInt(partes[2].trim());
                        String cep = partes[3].trim();
                        int tipo = Integer.parseInt(partes[4].trim());
                        String dadoEspecifico = partes[5].trim();

                        Partido partido = cadastroPartidos.buscarPorCodigo(codigoPartido);
                        Localidade localidade = cadastroLocalidades.buscarPorCep(cep);
                        if (partido == null || localidade == null)
                            continue;

                        Candidato candidato;
                        if (tipo == 1) {
                            double patrimonio = Double.parseDouble(dadoEspecifico.replace(",", "."));
                            candidato = new Presidente(numero, nome, partido, localidade, patrimonio);
                        } else if (tipo == 2) {
                            candidato = new Governador(numero, nome, partido, localidade, dadoEspecifico);
                        } else {
                            continue;
                        }
                        candidato.alterarSituacao(SituacaoCandidato.ELEGIVEL);

                        cadastroCandidatos.cadastrar(candidato);
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    private void carregarPartidos(Path caminho) {
        if (!Files.exists(caminho))
            return;
        try (BufferedReader br = Files.newBufferedReader(caminho)) {
            br.readLine();
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length == 2) {
                    try {
                        int cod = Integer.parseInt(partes[0].trim());
                        cadastroPartidos.cadastrar(new Partido(cod, partes[1].trim()));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    private void carregarVotosComFila(Path caminho) {
        if (!Files.exists(caminho))
            return;
        Queue<Voto> filaVotos = new ArrayDeque<>();

        try (BufferedReader br = Files.newBufferedReader(caminho)) {
            br.readLine();
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] partes = linha.split(";");
                if (partes.length == 4) {
                    try {
                        int id = Integer.parseInt(partes[0].trim());
                        int hora = Integer.parseInt(partes[1].trim());
                        int numCand = Integer.parseInt(partes[2].trim());
                        String cep = partes[3].trim();

                        Candidato c = cadastroCandidatos.buscarPorNumero(numCand);
                        Localidade l = cadastroLocalidades.buscarPorCep(cep);
                        filaVotos.offer(new Voto(id, hora, c, l));
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
        }
        while (!filaVotos.isEmpty()) {
            Voto voto = filaVotos.poll();
            try {
                cadastroVotos.cadastrar(voto);
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    public CadastroPartidos getCadastroPartidos() {
        return cadastroPartidos;
    }

    public CadastroLocalidades getCadastroLocalidades() {
        return cadastroLocalidades;
    }

    public CadastroCandidatos getCadastroCandidatos() {
        return cadastroCandidatos;
    }

    public CadastroVotos getCadastroVotos() {
        return cadastroVotos;
    }
}