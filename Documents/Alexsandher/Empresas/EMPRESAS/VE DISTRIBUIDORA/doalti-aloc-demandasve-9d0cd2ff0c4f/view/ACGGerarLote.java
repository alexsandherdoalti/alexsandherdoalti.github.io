package view;

import java.io.PrintWriter;
import java.io.StringWriter;

import org.cuckoo.core.ScheduledAction;
import org.cuckoo.core.ScheduledActionContext;
import service.Servico;

public class ACGGerarLote
        implements ScheduledAction {
    public void onTime(ScheduledActionContext scheduledActionContext) {
        try {
            Servico servico = Servico.getInstance();
            servico.geraLoteDeProduto();
        } catch (Exception e) {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            e.printStackTrace(pw);
            System.out.println("Erro na geração de lotes:");
            System.out.println("Causa: " + e.getCause());
            System.out.println("Mensagem: " + e.getMessage());
            System.out.println(sw.toString());
        }
    }
}
