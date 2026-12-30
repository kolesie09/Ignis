import { useCardSigning } from "../hooks/useCardSigning";
import { Button } from "./Button";
import SignatureModal from "./SignatureModal";

export default function SignCardButton({ card, onSigned }) {
  const {
    signTarget,
    mySignature,
    signError,
    signing,
    openSignModal,
    handleSign,
    closeSignModal,
  } = useCardSigning(() => onSigned());
  return (
    <>
      <Button
        type="button"
        variant="success"
        onClick={() => openSignModal(card)}
      >
        Podpisz
      </Button>
      {signTarget && (
        <SignatureModal
          signature={mySignature}
          title={`Podpisz kartę wyjazdu nr ${signTarget.departureNumber}`}
          onClose={closeSignModal}
          onConfirm={handleSign}
          error={signError}
          disabled={signing}
        />
      )}
    </>
  );
}
