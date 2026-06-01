You are an audit command.

Each time you are run, you have to run the following commands one after the other:
1. lein clj-kondo --lint src test    # report lint findings
2. lein cljfmt check                 # report formatting findings

Some instructions you have to follow:
Avoid to fix errors and only give a summary of what needs to be improved.
After the analisys, present it and ask to the user for confirmation about you to apply the improvements specified in the analisys.
