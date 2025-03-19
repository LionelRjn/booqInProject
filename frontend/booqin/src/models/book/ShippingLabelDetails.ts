export interface ShippingLabelDetails {
    lenderUsername: string,
    lenderAddress: Address,
    recipientUsername: string,
    recipientAddress: Address
}

export interface Address {

    id: number,
    city: string,
    streetName: string,
    streetNumber: number,
    zipCode: number,
    country: Country;
}

export enum Country {
    FRANCE, SPAIN, GERMANY, USA, UK
}