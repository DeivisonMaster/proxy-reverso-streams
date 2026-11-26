package br.com.streams.service;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@AllArgsConstructor
public class StreamProxyService {

    private final RestClient restClient;
    private static final Pattern SEGMENT_PATTERN = Pattern.compile("[0-9]+\\.ts");

    private static final Set<String> CAMERAS_AUTORIZADAS = Set.of(
            "brt_morrodaluz",
            "obraleblon_todimo",
            "brt_porto",
            "brt_xvnovembro",
            "brt_ganhatempo",
            "brt_shoppingpantanal",
            "obraleblon_postobr",
            "brt_femina",
            "portao1",
            "portao2",
            "portao3",
            "rio_juruena1",
            "rio_juruena2",
            "cot",
            "hospital",
            "hospital2",
            "ponte",
            "parquelago",
            "sinfra"
    );

    public byte[] obterStream(String cameraDoLocal, String arquivo) {
        validarCamera(cameraDoLocal);
        validarArquivo(arquivo);

        byte[] conteudo = restClient
                .get()
                .uri("/{cameraDoLocal}/{arquivo}", cameraDoLocal, arquivo)
                .retrieve()
                .body(byte[].class);

        if(conteudo == null){
            throw new IllegalArgumentException("Servidor de transmissão retornou conteudo vazio");
        }
        if(arquivo.endsWith(".m3u8")){
            return reescreverPlaylist(cameraDoLocal, conteudo);
        }

        return conteudo;
    }

    private void validarArquivo(String arquivo) {
        boolean playlist = arquivo.equals("index.m3u8");
        boolean segmento = SEGMENT_PATTERN
                .matcher(arquivo)
                .matches();

        if(!playlist && !segmento){
            throw new IllegalArgumentException("Arquivo de transmissão inválido");
        }
    }

    private void validarCamera(String camera) {
        if(!CAMERAS_AUTORIZADAS.contains(camera)){
            throw new IllegalArgumentException("Câmera não autorizada " + camera);
        }
    }

    private byte[] reescreverPlaylist(String camera, byte[] conteudo) {
        String playlist = new String(conteudo, StandardCharsets.UTF_8);

        StringBuilder resultado = new StringBuilder();

        for (String linha : playlist.split("\\R")) {
            String item = linha.trim();
            if (!item.isEmpty() && !item.startsWith("#")) {
                if (!SEGMENT_PATTERN.matcher(item).matches()) {
                    throw new IllegalArgumentException(
                            "Referência de segmento inválida");
                }
                item = "/api/streams/" + camera + "/" + item;
            }
            resultado.append(item).append("\n");
        }
        return resultado.toString().getBytes(StandardCharsets.UTF_8);
    }

    public MediaType obterContentType(String arquivo) {
        if (arquivo.endsWith(".m3u8")) {
            return MediaType.parseMediaType("application/vnd.apple.mpegurl");
        }
        return MediaType.parseMediaType("video/mp2t");
    }
}






















