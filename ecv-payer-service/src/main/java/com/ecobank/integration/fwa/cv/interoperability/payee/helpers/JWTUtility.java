package com.ecobank.integration.fwa.cv.interoperability.payee.helpers;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.*;
import java.util.function.Function;

@Slf4j
@Service
public class JWTUtility {

    @Value("${jwt.private.key}")
    private String jwt_private_key;

    @Value("${jwt.public.key}")
    private String jwt_public_key;

    private Map<String, Object> keys = new HashMap<String, Object>();

    public static Key generateKey() {
        String keyString = "eyJhbGciOeyJhbGciOiJIUzUxMiJ9iJIUzUxMiJ9";
        Key key = new SecretKeySpec(keyString.getBytes(), 0, keyString.getBytes().length, "AES");
        return key;
    }

    public JWTUtility() throws Exception {
        getRSAKeys();
    }

    private static PrivateKey getPrivateKey(String privateKeyPath) throws NoSuchAlgorithmException, IOException, InvalidKeySpecException {

        //final String privateKeyPath = props.getProperty(operatorCode+"_PRIVATE_KEY");
        //final String privateKeyPath = "/Users/danieldwomor/NetBeansProjects/mobilemoneyservices/privateKey.der";

        //log.debug("Private Key : " + privateKeyPath);
        byte[] key = readkeyFile(privateKeyPath);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(key)
                ;
        KeyFactory kf = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) kf.generatePrivate(keySpec);
        return privateKey;
    }

    public  PrivateKey getPrivateKey() {
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            String privateKeyContent = IOUtils.toString(new File(jwt_private_key).toURI(), "UTF-8");
            privateKeyContent = privateKeyContent.replaceAll("\\n", "").replace("-----BEGIN PRIVATE KEY-----", "").replace("-----END PRIVATE KEY-----", "");
            PKCS8EncodedKeySpec keySpecPKCS8 = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyContent.getBytes(StandardCharsets.UTF_8)));

            //RSAPrivateKey privateKey = (RSAPrivateKey) factory.generatePrivate(privKeySpec);

            PrivateKey privKey = kf.generatePrivate(keySpecPKCS8);

            return privKey;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException | IOException ex) {
            log.error(ex.getMessage());
            log.info("Exception " + Arrays.toString(ex.getStackTrace()).replaceAll(", ", "\n"));
        }

        return null;
    }

    private static PublicKey getPublicKey(String fileName) throws NoSuchAlgorithmException, IOException, InvalidKeySpecException {

        //final String pubKeyPath = props.getProperty(operatorCode + "_PUBLIC_KEY");
        byte[] key = readkeyFile(fileName);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(key)
                ;
        KeyFactory kf = KeyFactory.getInstance("RSA");
        RSAPublicKey pubKey = (RSAPublicKey) kf.generatePublic(keySpec);
        return pubKey;
    }

    private static byte[] readkeyFile(String fileName) throws IOException {
        byte[] data = null;
        FileInputStream input = new FileInputStream(fileName);
        data = new byte[input.available()];
        input.read(data);


        input.close();

        System.out.println("Key :" + data);
        return data;
    }

    public  PublicKey getPublicKey() {
        try {
            KeyFactory kf = KeyFactory.getInstance("RSA");
            String publicKeyContent = IOUtils.toString(new File(jwt_public_key).toURI(), "UTF-8");
            publicKeyContent = publicKeyContent.replaceAll("\\n", "").replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "");
            System.out.println("publicKeyContent : " + publicKeyContent);

            X509EncodedKeySpec keySpecX509 = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyContent.getBytes(StandardCharsets.UTF_8)));
            RSAPublicKey pubKey = (RSAPublicKey) kf.generatePublic(keySpecX509);

            return pubKey;
        } catch (NoSuchAlgorithmException | InvalidKeySpecException | IOException ex) {
            log.error(ex.getMessage());
            log.info("Exception " + Arrays.toString(ex.getStackTrace()).replaceAll(", ", "\n"));
        }

        return null;
    }

    private  KeyPair generateKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair pair = generator.generateKeyPair();

            return pair;
        } catch (NoSuchAlgorithmException ex) {
            log.error(ex.getMessage());
            log.info("Exception " + Arrays.toString(ex.getStackTrace()).replaceAll(", ", "\n"));
        }
        return null;
    }

    public  String issueToken(BillerInfo bInfo, String scope) {
        try {
            PrivateKey privateKey = getPrivateKey(bInfo.PRIVATE_KEY);
            Date expiry = new Date(System.currentTimeMillis() + Long.parseLong(String.valueOf(bInfo.getTOKEN_EXPIRY() * 60)) * 1000);
            Map<String, Object> claims = new HashMap<>();
            claims.put("scope", scope);
            String jwtToken = Jwts.builder()
                    .setSubject(bInfo.getSERVICE_NAME())
                    .setIssuer(bInfo.TOKEN_ISSUER)
                    .setIssuedAt(new Date())
                    .setExpiration(expiry)
                    .signWith(SignatureAlgorithm.RS256, privateKey)
                    //.setPayload(scope)
                    .addClaims(claims)
                    .compact();
            return jwtToken;
        }catch(Exception ex){
            log.error(ex.getMessage());
        }
        return null;
    }

    public Boolean validateToken(String token, String userName) throws InvalidKeySpecException, NoSuchAlgorithmException, IOException, URISyntaxException {
        final String username = getUsernameFromToken(token);
        return (username.equals(userName) && !isTokenExpired(token));
    }

    public String getUsernameFromToken(String token) throws InvalidKeySpecException, NoSuchAlgorithmException, IOException, URISyntaxException {
        return getClaimFromToken(token, Claims::getSubject);
    }

    public String getUserIdFromToken(String token) throws InvalidKeySpecException, NoSuchAlgorithmException, IOException, URISyntaxException {
        PublicKey publicKey = ( PublicKey)keys.get("public");
        return verifyToken(token, publicKey).getId();
        //return getClaimFromToken(token, Claims::getSubject);
    }

    public Boolean isTokenExpired(String token) {
        boolean rs = false;
        try {
            Date expiration = getExpirationDateFromToken(token);
            rs = expiration.before(new Date());
        } catch (InvalidKeySpecException | NoSuchAlgorithmException | IOException | URISyntaxException ex) {
            log.error(ex.getMessage());
            log.info("Exception " + Arrays.toString(ex.getStackTrace()).replaceAll(", ", "\n"));
        }
        return rs;
    }

    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) throws InvalidKeySpecException, NoSuchAlgorithmException, IOException, URISyntaxException {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    //Get Expire date of token
    public Date getExpirationDateFromToken(String token) throws InvalidKeySpecException, NoSuchAlgorithmException, IOException, URISyntaxException {
        PublicKey publicKey = ( PublicKey)keys.get("public");
        return verifyToken(token, publicKey).getExpiration();
    }

    public Claims getAllClaimsFromToken(String token) {
        //return Jwts.parser().setSigningKey(privateKey).parseClaimsJws(token).getBody();
        PublicKey publicKey = getPublicKey();
        return Jwts.parser().setSigningKey(publicKey).parseClaimsJws(token)
                .getBody();

        //return Jwts.parser().setSigningKey(secret).parseClaimsJws(token).getBody();
    }

    public Boolean checkToken(String token) {
        String userName = null;
        Boolean isValidated = false;
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        try {
            userName = getUsernameFromToken(token);
            log.info("token:: " + token);
            log.info("userName:: " + userName);

            isValidated = validateToken(token, userName);
        } catch (Exception e) {
            log.error("An error occured " + e);
            return isValidated;
        }

        return isValidated;
    }

    public  String generateToken(BillerInfo bInfo, String scope) {
        try {
            PrivateKey privateKey = (PrivateKey)keys.get("private");
            Map<String, Object> claims = new HashMap<String, Object>();

            // put your information into claim
            Date expiry = new Date(System.currentTimeMillis() + Long.parseLong(String.valueOf(bInfo.getTOKEN_EXPIRY() * 60)) * 1000);
            claims.put("scope", scope);
            log.info(String.valueOf(expiry));
            return Jwts.builder()
                    .setSubject(bInfo.getSERVICE_NAME())
                    .setIssuer(bInfo.TOKEN_ISSUER)
                    .setIssuedAt(new Date())
                    .setExpiration(expiry)
                    .setId(bInfo.getUSER_NAME())
                    .signWith(SignatureAlgorithm.RS256, privateKey)
                    //.setPayload(scope)
                    .addClaims(claims)
                    .compact();


        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private  Claims verifyToken(String token, PublicKey publicKey) {
        Claims claims;
        try {
            claims = Jwts.parser().setSigningKey(publicKey).parseClaimsJws(token.trim()).getBody();


        } catch (Exception ex) {
            log.error(ex.getMessage());
            claims = null;
        }
        return claims;
    }

    public  Map<String, Object> getRSAKeys() {
        try {
            //KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            //keyPairGenerator.initialize(2048);
            //KeyPair keyPair = keyPairGenerator.generateKeyPair();
            if( keys.get("private") == null || keys.get("public") == null){
                KeyPair keyPair = Keys.keyPairFor(SignatureAlgorithm.RS256);
                PrivateKey privateKey = keyPair.getPrivate();
                PublicKey publicKey = keyPair.getPublic();

                keys.put("private", privateKey);
                keys.put("public", publicKey);
                
                log.info("New KeyPair");
            }       

            return keys;
        }catch(Exception ex){
            log.error(ex.getMessage());
        }
        return null;
    }

}
