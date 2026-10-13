package ar.edu.utn.frba.ddsi.donatrack_frontend.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

public class UsuarioAuthenticationToken extends AbstractAuthenticationToken {

    private final UsuarioAutenticado principal;
    private final String credentials;

    public UsuarioAuthenticationToken(UsuarioAutenticado principal,
                                      String credentials,
                                      Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.principal = principal;
        this.credentials = credentials;
        setAuthenticated(true);
    }

    @Override
    public String getCredentials() {
        return this.credentials;
    }

    @Override
    public UsuarioAutenticado getPrincipal() {
        return this.principal;
    }
}
