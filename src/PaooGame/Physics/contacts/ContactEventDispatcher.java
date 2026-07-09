package PaooGame.Physics.contacts;

public class ContactEventDispatcher {
    public void dispatch(ContactPair pair) {
        switch (pair.state) {
            case Enter: onEnter(pair); break;
            case Stay:  onStay(pair);  break;
            case Exit:  onExit(pair);  break;
        }
    }

    private void onEnter(ContactPair pair) {
        if (pair.a.isTrigger() || pair.b.isTrigger()) {
            pair.a.getEntity().onTriggerEnter(pair.b);
            pair.b.getEntity().onTriggerEnter(pair.a);
        } else {
            pair.a.getEntity().onCollisionEnter(pair.b.getEntity());
            pair.b.getEntity().onCollisionEnter(pair.a.getEntity());
        }
    }

    private void onStay(ContactPair pair) {
        if (pair.a.isTrigger() || pair.b.isTrigger()) {
            pair.a.getEntity().onTriggerStay(pair.b);
            pair.b.getEntity().onTriggerStay(pair.a);
        } else {
            pair.a.getEntity().onCollisionStay(pair.b.getEntity());
            pair.b.getEntity().onCollisionStay(pair.a.getEntity());
        }
    }

    private void onExit(ContactPair pair) {
        if (pair.a.isTrigger() || pair.b.isTrigger()) {
            pair.a.getEntity().onTriggerExit(pair.b);
            pair.b.getEntity().onTriggerExit(pair.a);
        } else {
            pair.a.getEntity().onCollisionExit(pair.b.getEntity());
            pair.b.getEntity().onCollisionExit(pair.a.getEntity());
        }
    }
}