package utils;

import br.com.sankhya.jape.util.JapeSessionContext;
import br.com.sankhya.modelcore.auth.AuthenticationInfo;
import br.com.sankhya.ws.ServiceContext;

import java.math.BigDecimal;


public class AutenticacaoSankhya {
    public ServiceContext authentication() {
        System.out.println("================ ENTROU NA AUTENTICAÇÃO DO USUARIO ===============");
        AuthenticationInfo authInfo = new AuthenticationInfo("SUP", BigDecimal.ZERO, BigDecimal.ZERO, Integer.valueOf(2147483647));

        ServiceContext sctx = new ServiceContext(null);
        sctx.setAutentication(authInfo);
        sctx.putHttpSessionAttribute("usuario_logado", authInfo.getUserID());
        JapeSessionContext.putProperty("usuario_logado", authInfo.getUserID());
        sctx.setAttribute("usuario_logado", authInfo.getUserID());
        sctx.makeCurrent();

        System.out.println("================ SAIU NA AUTENTICAÇÃO DO USUARIO ===============");

        return sctx;
    }
}