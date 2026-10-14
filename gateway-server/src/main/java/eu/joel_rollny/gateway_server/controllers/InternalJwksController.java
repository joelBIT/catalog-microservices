package eu.joel_rollny.gateway_server.controllers;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Publishes the gateway's PUBLIC key so internal services can verify the JWTs it signs.
 * Only the public half is exposed. Lock this path down to the internal network if you prefer.
 */
@RestController
public class InternalJwksController {

    private final RSAKey signingKey;

    public InternalJwksController(RSAKey internalSigningKey) {
        this.signingKey = internalSigningKey;
    }

    @GetMapping(value = "/.well-known/internal-jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> jwks() {
        return new JWKSet(signingKey.toPublicJWK()).toJSONObject();
    }
}