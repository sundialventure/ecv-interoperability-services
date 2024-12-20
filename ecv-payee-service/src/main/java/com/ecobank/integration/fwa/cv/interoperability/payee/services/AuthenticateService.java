package com.ecobank.integration.fwa.cv.interoperability.payee.services;

import com.ecobank.integration.fwa.cv.interoperability.payee.configuration.DBConfiguration;
import com.ecobank.integration.fwa.cv.interoperability.payee.exception.RecordNotFoundException;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.BillerInfo;
import com.ecobank.integration.fwa.cv.interoperability.payee.helpers.JWTUtility;
import com.ecobank.integration.fwa.cv.interoperability.payee.repository.APIUserRepository;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.javatuples.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.r2dbc.core.DatabaseClient;


@Service
@Slf4j
public class AuthenticateService {

    private static long ttlMillis = 3600000;
    private static Key signingKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);

    @Autowired
    private DBConfiguration dbConfiguration;

    @Autowired
    private APIUserRepository repository;


    @Autowired
    BillerInfo billerInfo;

    @Autowired
    static JWTUtility jwtUtility;

    @Value("${jwt.private.key}")
    private String jwt_private_key;

    //Map<String, Object> rsakeys;

    static {
        try {
            jwtUtility = new JWTUtility();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    Map<String, Object> rsakeys = jwtUtility.getRSAKeys();

    @Autowired
    DatabaseClient databaseClient;

    public Pair<String,Date> GenerateHS512Token(String email, String username) {

        long nowMillis = System.currentTimeMillis();
        Date now = new Date();

        Map<String, Object> extraData = new HashMap<>();
        // extraData.put("timeStamp", LocalDateTime.now());
        extraData.put("username", username);
        extraData.put("email", email);
        // Let's set the JWT Claims
        JwtBuilder builder = Jwts.builder().setId(username).setIssuedAt(now).setSubject("User").setIssuer("EcobankSLEDSA")
                .signWith(signingKey).setClaims(extraData).setAudience("Ecobank")
                .setHeaderParam("AuthId", UUID.randomUUID().toString());

        // if it has been specified, let's add the expiration
        Date exp = null;
        if (ttlMillis >= 0) {
            long expMillis = nowMillis + ttlMillis;
            exp = new Date(expMillis);
            builder.setExpiration(exp);
        }
        return new Pair<String,Date>(builder.compact(),exp);
    }

    public Pair<String,Date> GenerateRS256Token(String email, String username) {
        try {
            rsakeys = jwtUtility.getRSAKeys();
            billerInfo.setSERVICE_NAME(email);
            billerInfo.setDESCRIPTION("ECOSLEDSA");
            billerInfo.setTOKEN_EXPIRY(6);
            billerInfo.setUSER_NAME(username);
            String token = jwtUtility.generateToken(billerInfo, "com.ecobank.integration.awa.sl.edsa");
            log.info(token);
            return new Pair<String,Date>(token, jwtUtility.getExpirationDateFromToken(token));

        }catch(Exception ex){
            log.error(ex.getMessage());
        }
        return new Pair<String,Date>(null, null);

    }

    


    public String getUserIdFromJWT(String jwt) {
        try {
            log.info("getUserIdFromJWT");
            log.info(jwt);
            rsakeys = jwtUtility.getRSAKeys();
            return jwtUtility.getUserIdFromToken(jwt.substring(7));
        } catch (Exception ex) {
            log.error(ex.getMessage(), ex);
            return null;
        }
    }

    public Mono<Pair<Boolean, Pair<String,Date>>> isUserValid(String username, String password) {
        try {
            return Mono.just(new Pair<Boolean, Pair<String,Date>>(true,GenerateRS256Token(username+"@ecobank.com", username)));
            //repository.findByUserName(username)
//            Mono<Map<String, Object>> userResult = databaseClient.sql("SELECT ecv_api_users.id, ecv_api_users.user_name, ecv_api_users.salt, ecv_api_users.enc_pass, ecv_api_users.status, ecv_api_users.last_access FROM ecv_api_users WHERE ecv_api_users.user_name = :username")
//                    .bind("username", username).fetch().one();
//            return userResult.map(user -> {
//                log.info("Test");
//                int uId = Integer.parseInt(user.get("id").toString());
//                String encPass = user.get("enc_pass").toString();
//
//                if(uId > 0 && password.compareTo(encPass) != 0){
//                    return new Pair<Boolean, Pair<String, Date>>(false, new Pair<>("Invalid Username or Password", null));
//                }
//                return new Pair<Boolean, Pair<String,Date>>(true,GenerateRS256Token(username+"@ecobank.com", username));
//            }).doOnError(err -> {
//                log.error(err.getMessage());
//            }).switchIfEmpty(Mono.error(new RecordNotFoundException(String.format("Client %s not found", username)  )));

        } catch (Exception e) {
            log.error(e.getMessage(),e);
            return Mono.just(new Pair<Boolean, Pair<String,Date>>(false,new Pair<>(e.getMessage(), null))) ;
        }

    }


    private boolean matchPasswordBCrpt(String plainPassword, String encodedPassword){
        BCryptPasswordEncoder sCryptPasswordEncoder = new BCryptPasswordEncoder(12);
        return sCryptPasswordEncoder.matches(plainPassword, encodedPassword);
    }

}
