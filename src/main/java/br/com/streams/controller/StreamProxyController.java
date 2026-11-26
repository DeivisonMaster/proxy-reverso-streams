package br.com.streams.controller;

import br.com.streams.service.StreamProxyService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/streams")
@Log4j2
@AllArgsConstructor
public class StreamProxyController {

    private final StreamProxyService streamProxyService;

    @GetMapping("/{cameraDoLocal}/{arquivo}")
    public ResponseEntity<byte[]> obterStream(@PathVariable String cameraDoLocal, @PathVariable String arquivo){
        log.info("DADOS DE ACESSO: Câmera do local {} ", cameraDoLocal);

        byte[] conteudo = streamProxyService.obterStream(cameraDoLocal, arquivo);

        return ResponseEntity.ok()
                .contentType(streamProxyService.obterContentType(arquivo))
                .cacheControl(CacheControl.noStore())
                .body(conteudo);
    }
}





























