#include <cassert>
#include <iostream>
#include <string>
#include <unordered_map>

using namespace std;

struct TransferEvent {
    string txn_id;
    string idempotency_key;
    string from_acc;
    string to_acc;
    long long amount; 
};
struct TransferResult {
    bool success;
    string reason;
    string original_txn_id;
};
class LedgerProcessor {
    unordered_map<string, long long> balances;
    unordered_map<string, TransferResult> processed;
public:
    void setBalance(const string& account, long long amount) {
        balances[account] = amount;
    }
    long long getBalance(const string& account) const {
        auto it = balances.find(account);
        return it == balances.end() ? 0 : it->second;
    }
    TransferResult process(const TransferEvent& ev) {
        auto seen = processed.find(ev.idempotency_key);
        if (seen != processed.end()) {
            return seen->second;
        }
        TransferResult result;
        if (ev.amount <= 0) {
            result = {false, "INVALID_AMOUNT", ev.txn_id};
        } else if (ev.from_acc == ev.to_acc) {
            result = {false, "SELF_TRANSFER", ev.txn_id};
        } else if (getBalance(ev.from_acc) < ev.amount) {
            result = {false, "INSUFFICIENT_BALANCE", ev.txn_id};
        } else {
            balances[ev.from_acc] -= ev.amount;
            balances[ev.to_acc] += ev.amount;
            result = {true, "SUCCESS", ev.txn_id};
        }
        processed[ev.idempotency_key] = result;
        return result;
    }
};

int main() {
    LedgerProcessor ledger;
    ledger.setBalance("Darika", 500);
    ledger.setBalance("Keerthana", 100);

    // Test 1: Normal valid transfer
    TransferResult r1 = ledger.process({"txn_1", "key_1", "Darika", "Keerthana", 200});
    assert(r1.success == true);
    assert(r1.reason == "SUCCESS");
    assert(r1.original_txn_id == "txn_1");
    assert(ledger.getBalance("Darika") == 300);
    assert(ledger.getBalance("Keerthana") == 300);

    // Test 2: Duplicate retry of a successful transfer 
    TransferResult r2 = ledger.process({"txn_2", "key_1", "Darika", "Keerthana", 200});
    assert(r2.success == true);
    assert(r2.reason == "SUCCESS");
    assert(r2.original_txn_id == "txn_1"); 
    assert(ledger.getBalance("Darika") == 300); 
    assert(ledger.getBalance("Keerthana") == 300);

    // Test 3: Overdraft (balance < amount)
    TransferResult r3 = ledger.process({"txn_3", "key_2", "Darika", "Keerthana", 400});
    assert(r3.success == false);
    assert(r3.reason == "INSUFFICIENT_BALANCE");
    assert(ledger.getBalance("Darika") == 300);
    assert(ledger.getBalance("Keerthana") == 300);

    // Test 4: Retry of a rejected transfer 
    ledger.setBalance("Darika", 1000);
    TransferResult r4 = ledger.process({"txn_4", "key_2", "Darika", "Keerthana", 400});
    assert(r4.success == false);
    assert(r4.reason == "INSUFFICIENT_BALANCE");
    assert(r4.original_txn_id == "txn_3");
    assert(ledger.getBalance("Darika") == 1000);

    // Test 5: Zero or negative amount
    TransferResult r5a = ledger.process({"txn_5", "key_3", "Darika", "Keerthana", 0});
    TransferResult r5b = ledger.process({"txn_6", "key_4", "Darika", "Keerthana", -50});
    assert(r5a.success == false && r5a.reason == "INVALID_AMOUNT");
    assert(r5b.success == false && r5b.reason == "INVALID_AMOUNT");
    assert(ledger.getBalance("Darika") == 1000);

    // Test 6: Self-transfer (from_acc == to_acc)
    TransferResult r6 = ledger.process({"txn_7", "key_5", "Darika", "Darika", 100});
    assert(r6.success == false);
    assert(r6.reason == "SELF_TRANSFER");
    assert(ledger.getBalance("Darika") == 1000);

    return 0;
}
