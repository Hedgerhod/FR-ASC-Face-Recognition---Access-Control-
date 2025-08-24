import { array, record, string } from "decoders";

export type GenericErrors = Record<string, string[]>;

export const genericErrorsDecoder = record(array(string));
