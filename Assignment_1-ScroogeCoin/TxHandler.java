import java.security.PublicKey;
import java.util.ArrayList;


public class TxHandler {

    /**
     * Creates a public ledger whose current UTXOPool (collection of unspent transaction outputs) is
     * {@code utxoPool}. This should make a copy of utxoPool by using the UTXOPool(UTXOPool uPool)
     * constructor.
     */

    private UTXOPool myPool;

    public TxHandler(UTXOPool utxoPool) {
        myPool = new UTXOPool(utxoPool);
    }

    /**
     * @return true if:
     * (1) all outputs claimed by {@code tx} are in the current UTXO pool, 
     * (2) the signatures on each input of {@code tx} are valid, 
     * (3) no UTXO is claimed multiple times by {@code tx},
     * (4) all of {@code tx}s output values are non-negative, and
     * (5) the sum of {@code tx}s input values is greater than or equal to the sum of its output
     *     values; and false otherwise.
     */
    public boolean isValidTx(Transaction tx) {
        // IMPLEMENT THIS
        Transaction.Input in;
        ArrayList<UTXO> utxoList;
        utxoList = new ArrayList<UTXO>();
        for (int i = 0; i < tx.numInputs(); i++){
            in = tx.getInput(i);
            UTXO utxo = new UTXO(in.prevTxHash, in.outputIndex);
            //Condition (1)
            if (!myPool.contains(utxo)){
                return false;
            }
            //Condition (2) 
            Transaction.Output out = myPool.getTxOutput(utxo);
            PublicKey pk = out.address;
            byte[] txSig = tx.getRawDataToSign(i);
            byte[] sig = in.signature;
            if (!Crypto.verifySignature(pk, txSig, sig)){
                return false;
            }
            //Condition (3)
            if (utxoList.contains(utxo)){
                return false;
            }         
            utxoList.add(utxo);
        }
        //Condition (4)
        for (int i =0; i<tx.numOutputs(); i++){
            Transaction.Output out = tx.getOutput(i);
            if (out.value<0){
                return false;
            }
        }
        //Condition (5)
        double totalInput = 0;
        double totalOutput = 0;
        
        ArrayList<Transaction.Input> inputs;
        ArrayList<Transaction.Output> outputs;
        inputs = new ArrayList<Transaction.Input>();
        outputs = new ArrayList<Transaction.Output>();
        inputs = tx.getInputs();
        outputs = tx.getOutputs();
        
        for (int i=0; i<tx.numOutputs(); i++){
            totalOutput = totalOutput + outputs.get(i).value;
        }
        for (int i=0; i<tx.numInputs(); i++){
            in = inputs.get(i);
            UTXO utxo = new UTXO(in.prevTxHash, in.outputIndex);
            Transaction.Output out = myPool.getTxOutput(utxo);
            out = myPool.getTxOutput(utxo);
            totalInput = totalInput+out.value;

        }
        if (totalInput < totalOutput){
            return false;
        }

        return true;
    }
    /**
     * Handles each epoch by receiving an unordered array of proposed transactions, checking each
     * transaction for correctness, returning a mutually valid array of accepted transactions, and
     * updating the current UTXO pool as appropriate.
     */
    public Transaction[] handleTxs(Transaction[] possibleTxs) {
        ArrayList<Transaction> validTxs;
        validTxs = new ArrayList<Transaction>();
        for (int i = 0; i < possibleTxs.length; i++){
            if (isValidTx(possibleTxs[i])==true){
                validTxs.add(possibleTxs[i]);
                Transaction tx = possibleTxs[i];
                for (int j = 0; j<tx.numInputs(); j++){
                    Transaction.Input in;
                    in = tx.getInput(j);
                    UTXO utxo = new UTXO(in.prevTxHash, in.outputIndex);
                    myPool.removeUTXO(utxo);
                }
                for (int j=0; j<tx.numOutputs(); j++){
                    Transaction.Output out;
                    out = tx.getOutput(j);
                    UTXO utxo = new UTXO(tx.getHash(), j);
                    myPool.addUTXO(utxo, out);
                }   
            }
        }
        return validTxs.toArray(new Transaction[validTxs.size()]);
    }
}
