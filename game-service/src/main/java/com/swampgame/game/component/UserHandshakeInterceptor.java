// package com.swampgame.game.component;

// import org.springframework.stereotype.Component;
// import org.springframework.web.socket.WebSocketHandler;
// import org.springframework.web.socket.server.HandshakeInterceptor;
// import org.springframework.http.server.ServerHttpRequest;
// import org.springframework.http.server.ServerHttpResponse;

// import java.util.Map;

// @Component
// public class UserHandshakeInterceptor implements HandshakeInterceptor {

//     @Override
//     public boolean beforeHandshake(ServerHttpRequest request,
//                                    ServerHttpResponse response,
//                                    WebSocketHandler wsHandler,
//                                    Map<String, Object> attributes) throws Exception {

//         // достаём userId из query param
//         String query = request.getURI().getQuery(); // userId=123
//         if (query != null && query.startsWith("userId=")) {
//             attributes.put("userId", query.substring(7));
//         }
//         return true;
//     }

//     @Override
//     public void afterHandshake(ServerHttpRequest request,
//                                ServerHttpResponse response,
//                                WebSocketHandler wsHandler,
//                                Exception exception) {
//     }
// }

