package view;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;

import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;
import br.com.sankhya.jape.vo.DynamicVO;
import model.NotaFiscal;
import org.cuckoo.core.ScheduledAction;
import org.cuckoo.core.ScheduledActionContext;
import service.Servico;

public class ACGGerarNotas
        implements ScheduledAction, AcaoRotinaJava {
    public void onTime(ScheduledActionContext scheduledActionContext) {
        System.out.println("################# Iniciou criação de notas de venda #############");
        try {
            Servico servico = Servico.getInstance();

            NotaFiscal venda = new NotaFiscal();
            venda.setCodEmp(BigDecimal.valueOf(1L));
            venda.setCodFunc(BigDecimal.valueOf(0L));
            venda.setCodParc(Servico.ESCAP_TECH);
            venda.setCodCencus(BigDecimal.valueOf(0L));
            venda.setCodNat(BigDecimal.valueOf(1010000L));
            venda.setCodTipVenda(BigDecimal.valueOf(15L));
            venda.setCodTipOperDestin(Servico.TOP_SAIDA);
            venda.setSerieNotaDestin(String.valueOf(BigDecimal.valueOf(1L)));

            servico.control(venda);
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            System.out.println("Erro na ação agendada de venda " + e.getCause());
            System.out.println(sw.toString());
        }
        System.out.println("################ Finalizou o criar notas de venda #############");
    }

    @Override
    public void doAction(ContextoAcao contexto) throws Exception {
        System.out.println("################# Iniciou criação de notas de venda #############");
        try {
            Servico servico = Servico.getInstance();

            NotaFiscal venda = new NotaFiscal();
            venda.setCodEmp(BigDecimal.valueOf(1L));
            venda.setCodFunc(BigDecimal.valueOf(0L));
            venda.setCodParc(Servico.ESCAP_TECH);
            venda.setCodCencus(BigDecimal.valueOf(0L));
            venda.setCodNat(BigDecimal.valueOf(1010000L));
            venda.setCodTipVenda(BigDecimal.valueOf(52L));
            venda.setCodTipOperDestin(Servico.TOP_SAIDA);
            venda.setSerieNotaDestin("1");
            //venda.setNumNota(BigDecimal.ZERO);

            DynamicVO vendaVO = servico.control(venda);
            DynamicVO compraVO = null;
            BigDecimal nuNotaCompra = BigDecimal.ZERO;
//            if (vendaVO.asBigDecimal("NUNOTA").compareTo(BigDecimal.ZERO)==1){
//                NotaFiscal compra = new NotaFiscal();
//                compra.setCodEmp(BigDecimal.valueOf(2));
//                compra.setCodFunc(BigDecimal.valueOf(0L));
//                compra.setCodParc(Servico.VE_DIST);
//                compra.setCodCencus(BigDecimal.valueOf(0L));
//                compra.setCodNat(BigDecimal.valueOf(1010000L));
//                compra.setCodTipVenda(BigDecimal.valueOf(88L));
//                compra.setCodTipOperDestin(Servico.TOP_ENTRADA);
//                compra.setSerieNotaDestin(String.valueOf(BigDecimal.valueOf(1L)));
//                compra.setNumNota(vendaVO.asBigDecimalOrZero("NUMNOTA"));
//                compra.setChaveNfe(vendaVO.asString("CHAVENFE"));
//                compraVO = servico.control(compra);
//                nuNotaCompra = compraVO.asBigDecimal("NUNOTA");
//            }
            contexto.setMensagemRetorno("Venda gerada: "+vendaVO.asBigDecimal("NUNOTA"));
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        }
        System.out.println("################ Finalizou o criar notas de venda #############");
    }
}