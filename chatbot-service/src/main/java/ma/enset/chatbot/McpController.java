package ma.enset.chatbot;
import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.web.bind.annotation.*;import org.springframework.web.client.RestClient;
import java.util.*;
@RestController @RequestMapping("/mcp")
public class McpController {
 private final RestClient http=RestClient.create();
 @Value("${services.beneficiary-url:http://localhost:8081}") String beneficiaryUrl;
 @Value("${services.transfer-url:http://localhost:8082}") String transferUrl;
 // Minimal JSON-RPC 2.0 MCP-style tools endpoint for the exam POC.
 @PostMapping public Map<String,Object> handle(@RequestBody Map<String,Object> request) {
  Object id=request.getOrDefault("id",1);String method=String.valueOf(request.get("method"));
  if("initialize".equals(method)) return response(id,Map.of("protocolVersion","2024-11-05","capabilities",Map.of("tools",Map.of()),"serverInfo",Map.of("name","banking-assistant","version","1.0.0")));
  if("tools/list".equals(method)) return response(id,Map.of("tools",List.of(
   Map.of("name","list_beneficiaries","description","List bank beneficiaries","inputSchema",Map.of("type","object","properties",Map.of())),
   Map.of("name","list_transfers","description","List bank transfers","inputSchema",Map.of("type","object","properties",Map.of()))
  )));
  if("tools/call".equals(method)) {
   Map<?,?> params=(Map<?,?>)request.getOrDefault("params",Map.of());String tool=String.valueOf(params.get("name"));
   Object result=switch(tool){
    case "list_beneficiaries" -> http.get().uri(beneficiaryUrl+"/api/beneficiaries").retrieve().body(Object.class);
    case "list_transfers" -> http.get().uri(transferUrl+"/api/transfers").retrieve().body(Object.class);
    default -> Map.of("error","Unknown tool: "+tool);
   };
   return response(id,Map.of("content",List.of(Map.of("type","text","text",String.valueOf(result)))));
  }
  return Map.of("jsonrpc","2.0","id",id,"error",Map.of("code",-32601,"message","Method not found"));
 }
 private Map<String,Object> response(Object id,Object result){return Map.of("jsonrpc","2.0","id",id,"result",result);}
}
