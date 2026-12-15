// Permet d'ouvrir une fenêtre <b-modal id="..."> depuis la directive v-b-modal.
type ModalApi = { show: () => void; hide: () => void; toggle: () => void };

const modals = new Map<string, ModalApi>();

export const registerModal = (id: string, api: ModalApi) => modals.set(id, api);
export const unregisterModal = (id: string) => modals.delete(id);
export const showModal = (id: string) => modals.get(id)?.show();
export const hideModal = (id: string) => modals.get(id)?.hide();
