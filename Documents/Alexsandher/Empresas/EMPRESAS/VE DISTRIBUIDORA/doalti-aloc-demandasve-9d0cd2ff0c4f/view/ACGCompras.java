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

public class ACGCompras
        implements ScheduledAction, AcaoRotinaJava {
    public void onTime(ScheduledActionContext scheduledActionContext) {
        try {
            Servico servico = Servico.getInstance();

            NotaFiscal entrada = new NotaFiscal();
            entrada.setCodEmp(BigDecimal.valueOf(2L));
            entrada.setCodFunc(BigDecimal.valueOf(0L));
            entrada.setCodParc(Servico.VE_DIST);
            entrada.setCodCencus(BigDecimal.valueOf(0L));
            entrada.setCodNat(BigDecimal.valueOf(2010000L));
            entrada.setCodTipVenda(BigDecimal.valueOf(40L));
            entrada.setCodTipOperDestin(Servico.TOP_ENTRADA);
            entrada.setSerieNotaDestin(String.valueOf(BigDecimal.valueOf(1L)));

            servico.control(entrada);
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            System.out.println("Erro na ação agendada de compra " + e.getCause());
            System.out.println(sw.toString());
        }
    }

    @Override
    public void doAction(ContextoAcao contexto) throws Exception {
        DynamicVO compraVO = null;
        BigDecimal nuNotaCompra = BigDecimal.ZERO;
        Servico servico = new Servico();
        try {
            NotaFiscal compra = new NotaFiscal();
            compra.setCodEmp(BigDecimal.valueOf(2));
            compra.setCodFunc(BigDecimal.valueOf(0L));
            compra.setCodParc(Servico.VE_DIST);
            compra.setCodCencus(BigDecimal.valueOf(0L));
            compra.setCodNat(BigDecimal.valueOf(1010000L));
            compra.setCodTipVenda(BigDecimal.valueOf(88L));
            compra.setCodTipOperDestin(Servico.TOP_ENTRADA);
            compra.setSerieNotaDestin(String.valueOf(BigDecimal.valueOf(1L)));
            compraVO = servico.control(compra);
            nuNotaCompra = compraVO.asBigDecimalOrZero("NUNOTA");
            contexto.setMensagemRetorno("Notas de compra geradas!");
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            System.out.println(sw.toString());
            contexto.setMensagemRetorno(sw.toString());
        }
    }
}