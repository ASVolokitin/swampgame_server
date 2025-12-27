// package com.swampgame.game.component;

// import com.swampgame.game.domain.entity.UserPrincipal;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.http.server.ServerHttpRequest;
// import org.springframework.stereotype.Component;
// import org.springframework.util.MultiValueMap;
// import org.springframework.web.socket.WebSocketHandler;
// import org.springframework.web.socket.server.support.DefaultHandshakeHandler;
// import org.springframework.web.util.UriComponentsBuilder;

// import java.security.Principal;
// import java.util.Map;
// import java.util.UUID;

// @Slf4j
// public class UserHandshakeHandler extends DefaultHandshakeHandler {

//     @Override
//     protected Principal determineUser(ServerHttpRequest request,
//             WebSocketHandler wsHandler,
//             Map<String, Object> attributes) {

//                 String randomId = UUID.randomUUID().toString();
//                 log.info(randomId + "joined");
//                 return new UserPrincipal(111L);

//     }

// }