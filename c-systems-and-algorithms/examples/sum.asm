; Sample Neander assembly program
; Computes (~MEM[80] + MEM[81]) and stores the result in MEM[83]
LDA 80
NOT
ADD 81
STA 83
HLT
