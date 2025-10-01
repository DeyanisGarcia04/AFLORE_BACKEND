package com.Egresados.backend_p.e.Utils.LDAP;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.naming.*;
import javax.naming.directory.*;
import java.util.Hashtable;

@Service
public class LdapAuthService {

    @Value("${ldap.host}")
    private String ldapHost;

    @Value("${ldap.port}")
    private int ldapPort;

    @Value("${ldap.username}")
    private String serviceUser;

    @Value("${ldap.password}")
    private String servicePassword;

    @Value("${ldap.base-dn}")
    private String baseDn;

    @Value("${ldap.search-filter}")
    private String searchFilter;

    @Value("${ldap.use-ssl:true}")
    private boolean useSsl;

    public boolean authenticate(String username, String password) {
        String protocol = useSsl ? "ldaps" : "ldap";
        String url = protocol + "://" + ldapHost + ":" + ldapPort;

        try {
            String userDn = findUserDn(username, url);
            return authenticateUser(userDn, password, url);
        } catch (NamingException e) {
            throw new RuntimeException("Error de autenticación LDAP", e);
        }
    }

    private String findUserDn(String username, String url) throws NamingException {
        Hashtable<String, Object> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, url);
        env.put(Context.SECURITY_AUTHENTICATION, "simple");
        env.put(Context.SECURITY_PRINCIPAL, serviceUser);
        env.put(Context.SECURITY_CREDENTIALS, servicePassword);

        DirContext ctx = new InitialDirContext(env);

        try {
            String filter = searchFilter.replace("{0}", username);
            SearchControls controls = new SearchControls();
            controls.setSearchScope(SearchControls.SUBTREE_SCOPE);

            NamingEnumeration<SearchResult> results = ctx.search(baseDn, filter, controls);

            if (results.hasMore()) {
                SearchResult result = results.next();
                return result.getNameInNamespace();
            }
            throw new RuntimeException("Usuario no encontrado en LDAP");
        } finally {
            ctx.close();
        }
    }

    private boolean authenticateUser(String userDn, String password, String url) {
        Hashtable<String, String> env = new Hashtable<>();
        env.put(Context.INITIAL_CONTEXT_FACTORY, "com.sun.jndi.ldap.LdapCtxFactory");
        env.put(Context.PROVIDER_URL, url);
        env.put(Context.SECURITY_PRINCIPAL, userDn);
        env.put(Context.SECURITY_CREDENTIALS, password);

        try {
            DirContext ctx = new InitialDirContext(env);
            ctx.close();
            return true;
        } catch (AuthenticationException e) {
            return false;
        } catch (NamingException e) {
            throw new RuntimeException("Error de conexión LDAP", e);
        }
    }
}
