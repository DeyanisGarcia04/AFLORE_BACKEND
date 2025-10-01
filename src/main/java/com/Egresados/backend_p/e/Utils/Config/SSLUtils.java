package com.Egresados.backend_p.e.Utils.Config;

import javax.net.ssl.*;
import java.net.Socket;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;

public class SSLUtils {

    public static void disableSSLVerification() {
        try {
            // Crear un trust manager que no valide nada
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() {
                            return null;
                        }
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
                        }
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {
                        }
                    }
            };

            // Crear un manager de claves que no valide nada
            KeyManager[] keyManagers = new KeyManager[]{
                    new X509KeyManager() {
                        public String chooseClientAlias(String[] keyType, Principal[] issuers, Socket socket) { return null; }
                        public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) { return null; }
                        public X509Certificate[] getCertificateChain(String alias) { return null; }
                        public String[] getClientAliases(String keyType, Principal[] issuers) { return null; }
                        public String[] getServerAliases(String keyType, Principal[] issuers) { return null; }
                        public PrivateKey getPrivateKey(String alias) { return null; }
                    }
            };

            // Instalar los managers
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(keyManagers, trustAllCerts, new java.security.SecureRandom());
            SSLContext.setDefault(sc);

            // Crear hostname verifier que acepte todo
            HostnameVerifier allHostsValid = (hostname, session) -> true;
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
