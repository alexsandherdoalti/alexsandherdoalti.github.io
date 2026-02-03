/*     */ package model;

 import java.math.BigDecimal;


 public class ItensNota
 {
   private BigDecimal CodEmp;
   private BigDecimal Codprod;
   private BigDecimal QtdNeg;
   private Double VlrUnit;
   private String CodVol;
   private String Controle;
   private BigDecimal CodLocalOrig;
   private Double PercDesc;
   private Double VlrDesc;
   private Double VlrTot;
   private BigDecimal vlrST;
   private BigDecimal baseST;
   private BigDecimal codTrib;

     @Override
     public String toString() {
         return "ItensNota{" +
                 "CodEmp=" + CodEmp +
                 ", Codprod=" + Codprod +
                 ", QtdNeg=" + QtdNeg +
                 ", VlrUnit=" + VlrUnit +
                 ", CodVol='" + CodVol + '\'' +
                 ", Controle='" + Controle + '\'' +
                 ", CodLocalOrig=" + CodLocalOrig +
                 ", PercDesc=" + PercDesc +
                 ", VlrDesc=" + VlrDesc +
                 ", VlrTot=" + VlrTot +
                 ", vlrST=" + vlrST +
                 ", baseST=" + baseST +
                 ", codTrib=" + codTrib +
                 '}';
     }

     public BigDecimal getCodTrib() {
         return codTrib;
     }

     public void setCodTrib(BigDecimal codTrib) {
         this.codTrib = codTrib;
     }

     public String getCodVol() {
     return this.CodVol;
   }

   public void setCodVol(String codVol) {
     this.CodVol = codVol;
   }

   public Double getVlrDesc() {
     return this.VlrDesc;
   }

   public void setVlrDesc(Double vlrDesc) {
     this.VlrDesc = vlrDesc;
   }

   public BigDecimal getCodEmp() {
     return this.CodEmp;
   }

   public void setCodEmp(BigDecimal codEmp) {
     this.CodEmp = codEmp;
   }

   public BigDecimal getCodprod() {
     return this.Codprod;
   }

   public void setCodprod(BigDecimal codprod) {
     this.Codprod = codprod;
   }

   public BigDecimal getQtdNeg() {
     return this.QtdNeg;
   }

   public void setQtdNeg(BigDecimal qtdNeg) {
     this.QtdNeg = qtdNeg;
   }

   public Double getVlrUnit() {
     return this.VlrUnit;
   }

   public void setVlrUnit(Double vlrUnit) {
     this.VlrUnit = vlrUnit;
   }

   public String getControle() {
     return this.Controle;
   }

   public void setControle(String controle) {
     this.Controle = controle;
   }

   public BigDecimal getCodLocalOrig() {
     return this.CodLocalOrig;
   }

   public void setCodLocalOrig(BigDecimal codLocalOrig) {
     this.CodLocalOrig = codLocalOrig;
   }

   public Double getPercDesc() {
     return this.PercDesc;
   }

   public void setPercDesc(Double percDesc) {
     this.PercDesc = percDesc;
   }

   public Double getVlrTot() {
     return this.VlrTot;
   }

   public void setVlrTot(Double vlrTot) {
     this.VlrTot = vlrTot;
   }

     public BigDecimal getVlrST() {
         return vlrST;
     }

     public void setVlrST(BigDecimal vlrST) {
         this.vlrST = vlrST;
     }

     public BigDecimal getBaseST() {
         return baseST;
     }

     public void setBaseST(BigDecimal baseST) {
         this.baseST = baseST;
     }
 }