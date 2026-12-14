package com.yshan.push.assets.fetch.rss;

import lombok.extern.slf4j.Slf4j;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

/**
 * RSS 拉取使用的 TLS 配置。默认仍走 JDK 信任库；另外补上 JDK 8 未内置、
 * 但已被 Chrome / Mozilla / Apple / Microsoft 收录的 CFCA EV ROOT。
 * 新华网等站点的证书链签发到这张根，只靠 cacerts 会报 PKIX path building failed。
 */
@Slf4j
final class RssTrust {

    /**
     * CFCA EV ROOT 的 SHA-256，与 CCADB / Chrome Root Store 公布值一致。
     * 资源文件被换掉时拒绝加载，避免误信任别的证书。
     */
    private static final String CFCA_EV_ROOT_SHA256 = "5cc3d78e4e1d5e45547a04e6873e64f90cf9536d1ccc2ef800f355c4c5fd70fd";

    private static final String CERT_RESOURCE = "/certs/cfca-ev-root.pem";

    private static final String TLS_12 = "TLSv1.2";

    private static final X509TrustManager TRUST_MANAGER = loadTrustManager();

    private static final SSLSocketFactory SOCKET_FACTORY = createSocketFactory(TRUST_MANAGER, "TLS");

    /**
     * 与 {@link #SOCKET_FACTORY} 使用同一套证书校验，但握手只启用 TLSv1.2。
     * JDK 8 访问 Cloudflare / Medium 时若协商 TLS 1.3，对端常直接断开。
     */
    private static final SSLSocketFactory TLS12_SOCKET_FACTORY = new Tls12OnlySocketFactory(createSocketFactory(TRUST_MANAGER, TLS_12));

    private RssTrust() {
    }

    static SSLSocketFactory socketFactory() {
        return SOCKET_FACTORY;
    }

    static SSLSocketFactory tls12SocketFactory() {
        return TLS12_SOCKET_FACTORY;
    }

    private static X509TrustManager loadTrustManager() {
        try {
            X509TrustManager system = trustManager(null);
            X509TrustManager extra = cfcaTrustManager();
            return extra == null ? system : new CompositeX509TrustManager(system, extra);
        }
        catch (Exception ex) {
            log.warn("初始化RSS证书信任库失败，回退到JDK默认信任库", ex);
            return null;
        }
    }

    /**
     * manager 为空时走 JDK 默认信任库，仍然校验证书，不信任所有证书。
     */
    private static SSLSocketFactory createSocketFactory(X509TrustManager manager, String protocol) {
        try {
            SSLContext context = SSLContext.getInstance(protocol);
            if (manager == null) {
                context.init(null, null, null);
            }
            else {
                context.init(null, new TrustManager[]{manager}, null);
            }
            return context.getSocketFactory();
        }
        catch (Exception ex) {
            log.warn("初始化RSS TLS套接字工厂失败，协议={}，回退到JDK默认工厂", protocol, ex);
            return (SSLSocketFactory) SSLSocketFactory.getDefault();
        }
    }

    private static X509TrustManager cfcaTrustManager() {
        try (InputStream input = RssTrust.class.getResourceAsStream(CERT_RESOURCE)) {
            if (input == null) {
                log.warn("未找到{}，CFCA站点仍可能拉取失败", CERT_RESOURCE);
                return null;
            }
            CertificateFactory factory = CertificateFactory.getInstance("X.509");
            X509Certificate certificate = (X509Certificate) factory.generateCertificate(input);
            String fingerprint = sha256(certificate.getEncoded());
            if (!CFCA_EV_ROOT_SHA256.equals(fingerprint)) {
                log.warn("CFCA EV ROOT指纹不匹配，已忽略该证书。期望={}，实际={}", CFCA_EV_ROOT_SHA256, fingerprint);
                return null;
            }
            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(null, null);
            keyStore.setCertificateEntry("cfca-ev-root", certificate);
            log.info("RSS信任库已补充CFCA EV ROOT");
            return trustManager(keyStore);
        }
        catch (Exception ex) {
            log.warn("加载CFCA EV ROOT失败，CFCA站点仍可能拉取失败", ex);
            return null;
        }
    }

    private static X509TrustManager trustManager(KeyStore keyStore) throws Exception {
        TrustManagerFactory factory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        factory.init(keyStore);
        for (TrustManager trustManager : factory.getTrustManagers()) {
            if (trustManager instanceof X509TrustManager) {
                return (X509TrustManager) trustManager;
            }
        }
        throw new IllegalStateException("未找到X509TrustManager");
    }

    private static String sha256(byte[] encoded) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256").digest(encoded);
        StringBuilder builder = new StringBuilder(digest.length * 2);
        for (byte current : digest) {
            builder.append(Character.forDigit((current >> 4) & 0xF, 16));
            builder.append(Character.forDigit(current & 0xF, 16));
        }
        return builder.toString();
    }

    /**
     * 先用 JDK 默认信任库校验；只有默认库建不了证书路径时，再用补充的根证书重试。
     * 主机名、有效期、证书链校验都保留。
     */
    private static final class CompositeX509TrustManager implements X509TrustManager {

        private final X509TrustManager system;

        private final X509TrustManager extra;

        private CompositeX509TrustManager(X509TrustManager system, X509TrustManager extra) {
            this.system = system;
            this.extra = extra;
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            system.checkClientTrusted(chain, authType);
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            try {
                system.checkServerTrusted(chain, authType);
            }
            catch (CertificateException systemFailure) {
                try {
                    extra.checkServerTrusted(chain, authType);
                }
                catch (CertificateException extraFailure) {
                    systemFailure.addSuppressed(extraFailure);
                    throw systemFailure;
                }
            }
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            X509Certificate[] systemIssuers = system.getAcceptedIssuers();
            X509Certificate[] extraIssuers = extra.getAcceptedIssuers();
            X509Certificate[] merged = new X509Certificate[systemIssuers.length + extraIssuers.length];
            System.arraycopy(systemIssuers, 0, merged, 0, systemIssuers.length);
            System.arraycopy(extraIssuers, 0, merged, systemIssuers.length, extraIssuers.length);
            return merged;
        }
    }

    /**
     * 在委托工厂返回的套接字上只留下 TLSv1.2。证书校验仍由委托工厂的 TrustManager 完成。
     */
    private static final class Tls12OnlySocketFactory extends SSLSocketFactory {

        private final SSLSocketFactory delegate;

        private Tls12OnlySocketFactory(SSLSocketFactory delegate) {
            this.delegate = delegate;
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return delegate.getDefaultCipherSuites();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return delegate.getSupportedCipherSuites();
        }

        @Override
        public Socket createSocket() throws IOException {
            return enforce(delegate.createSocket());
        }

        @Override
        public Socket createSocket(Socket socket, String host, int port, boolean autoClose) throws IOException {
            return enforce(delegate.createSocket(socket, host, port, autoClose));
        }

        @Override
        public Socket createSocket(Socket socket, InputStream consumed, boolean autoClose) throws IOException {
            return enforce(delegate.createSocket(socket, consumed, autoClose));
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException {
            return enforce(delegate.createSocket(host, port));
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException {
            return enforce(delegate.createSocket(host, port, localHost, localPort));
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            return enforce(delegate.createSocket(host, port));
        }

        @Override
        public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
            return enforce(delegate.createSocket(address, port, localAddress, localPort));
        }

        private Socket enforce(Socket socket) {
            if (socket instanceof SSLSocket) {
                ((SSLSocket) socket).setEnabledProtocols(new String[]{TLS_12});
            }
            return socket;
        }
    }
}
