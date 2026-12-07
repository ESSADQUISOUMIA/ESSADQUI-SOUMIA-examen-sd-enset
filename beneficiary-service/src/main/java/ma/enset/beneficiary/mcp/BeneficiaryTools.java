package ma.enset.beneficiary.mcp;

import ma.enset.beneficiary.coreapi.Queries.*;
import ma.enset.beneficiary.query.Beneficiary;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP exposes au chatbot : uniquement la partie LECTURE (CQRS - Query side). */
@Component
public class BeneficiaryTools {
    private final QueryGateway queryGateway;
    public BeneficiaryTools(QueryGateway queryGateway) { this.queryGateway = queryGateway; }

    @Tool(description = "Liste tous les beneficiaires de la banque")
    public List<Beneficiary> listBeneficiaries() {
        return queryGateway.query(new GetAllBeneficiariesQuery(), ResponseTypes.multipleInstancesOf(Beneficiary.class)).join();
    }

    @Tool(description = "Retourne un beneficiaire a partir de son identifiant")
    public Beneficiary getBeneficiary(@ToolParam(description = "identifiant du beneficiaire") String id) {
        return queryGateway.query(new GetBeneficiaryByIdQuery(id), ResponseTypes.instanceOf(Beneficiary.class)).join();
    }

    @Configuration
    static class McpConfig {
        @Bean
        ToolCallbackProvider beneficiaryToolProvider(BeneficiaryTools tools) {
            return MethodToolCallbackProvider.builder().toolObjects(tools).build();
        }
    }
}
