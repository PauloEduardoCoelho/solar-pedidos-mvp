package br.com.paulo.solarpedidos.service;

import br.com.paulo.solarpedidos.exception.RegraNegocioException;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class WhatsAppLinkService {

    public String gerarLink(String telefone, String mensagem) {
        String telefoneLimpo = telefone == null ? "" : telefone.replaceAll("\\D", "");

        if (telefoneLimpo.length() < 10) {
            throw new RegraNegocioException("Telefone/WhatsApp do fornecedor está inválido.");
        }

        String mensagemEncoded = URLEncoder.encode(mensagem, StandardCharsets.UTF_8);
        return "https://wa.me/" + telefoneLimpo + "?text=" + mensagemEncoded;
    }
}
